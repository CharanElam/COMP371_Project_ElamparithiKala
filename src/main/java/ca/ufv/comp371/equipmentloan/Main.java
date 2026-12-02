package ca.ufv.comp371.equipmentloan;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Scanner;

import org.bson.Document;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;

import ca.ufv.comp371.equipmentloan.domain.EquipmentType;
import ca.ufv.comp371.equipmentloan.domain.GradLevel;
import ca.ufv.comp371.equipmentloan.domain.Student;
import ca.ufv.comp371.equipmentloan.domain.StudentStatus;
import ca.ufv.comp371.equipmentloan.persistence.mongo.MongoConfig;
import ca.ufv.comp371.equipmentloan.persistence.mongo.MongoEquipmentItemRepository;
import ca.ufv.comp371.equipmentloan.persistence.mongo.MongoEquipmentTypeRepository;
import ca.ufv.comp371.equipmentloan.persistence.mongo.MongoLoanRepository;
import ca.ufv.comp371.equipmentloan.persistence.mongo.MongoStudentRepository;
import ca.ufv.comp371.equipmentloan.repository.EquipmentItemRepository;
import ca.ufv.comp371.equipmentloan.repository.EquipmentTypeRepository;
import ca.ufv.comp371.equipmentloan.repository.LoanRepository;
import ca.ufv.comp371.equipmentloan.repository.RepositoryException;
import ca.ufv.comp371.equipmentloan.repository.StudentRepository;
import ca.ufv.comp371.equipmentloan.rule.BorrowingRuleSelector;
import ca.ufv.comp371.equipmentloan.service.EquipmentService;
import ca.ufv.comp371.equipmentloan.service.LoanService;
import ca.ufv.comp371.equipmentloan.ui.ConsoleMenu;

/*
COMPOSITION ROOT: the only place that creates the concrete MongoDB repositories
and connects the objects together (constructor dependency injection).
*/
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Path configFile = Path.of("config", "mongodb.properties");
        try {
            MongoConfig config = MongoConfig.load(configFile);

            try (MongoClient client = config.connect();
                 Scanner scanner = new Scanner(System.in)) {

                MongoDatabase database = client.getDatabase(config.databaseName());
                database.runCommand(new Document("ping", 1));   // fails fast if MongoDB is unreachable

                StudentRepository students = new MongoStudentRepository(database.getCollection("students"));
                EquipmentTypeRepository types = new MongoEquipmentTypeRepository(database.getCollection("equipment_types"));
                EquipmentItemRepository items = new MongoEquipmentItemRepository(database.getCollection("equipment_items"));
                LoanRepository loans = new MongoLoanRepository(database.getCollection("loans"));

                EquipmentService equipmentService = new EquipmentService(types, items);
                LoanService loanService = new LoanService(students, items, loans,
                        new BorrowingRuleSelector(), Clock.systemDefaultZone());

                seedIfEmpty(students, equipmentService);
                new ConsoleMenu(scanner, loanService, equipmentService).run();
            }
        } catch (IllegalStateException | IllegalArgumentException | RepositoryException ex) {
            System.err.println("Application could not start: " + ex.getMessage());
        } catch (IOException ex) {
            System.err.println("Could not read " + configFile + ". Run from the project root folder.");
        } catch (Exception ex) {
            System.err.println("Application could not connect to MongoDB. Check config/mongodb.properties"
                    + " and the Atlas Network Access list.");
            System.err.println("Diagnostic type: " + ex.getClass().getSimpleName());
        }
    }

    //Loads sample data the first time only, so data from earlier runs is kept.
    private static void seedIfEmpty(StudentRepository students, EquipmentService equipment) {
        if (!equipment.listTypes().isEmpty()) {
            return;
        }
        EquipmentType laptop = equipment.addEquipmentType("Laptop", "14-inch student laptop");
        EquipmentType camera = equipment.addEquipmentType("Camera", "DSLR camera kit");
        EquipmentType arduino = equipment.addEquipmentType("Arduino Kit", "Arduino Uno starter kit");

        equipment.addEquipmentItem("LAP-001", laptop.getTypeID());
        equipment.addEquipmentItem("LAP-002", laptop.getTypeID());
        equipment.addEquipmentItem("CAM-001", camera.getTypeID());
        equipment.addEquipmentItem("ARD-001", arduino.getTypeID());
        equipment.addEquipmentItem("ARD-002", arduino.getTypeID());

        students.save(new Student("S1001", "Alex Kim", GradLevel.UNDERGRADUATE, StudentStatus.ACTIVE));
        students.save(new Student("S1002", "Priya Shah", GradLevel.POSTGRADUATE, StudentStatus.ACTIVE));
        students.save(new Student("S1003", "Sam Lee", GradLevel.UNDERGRADUATE, StudentStatus.INACTIVE));
        System.out.println("Sample data loaded (3 students, 3 equipment types, 5 items).");
    }
}