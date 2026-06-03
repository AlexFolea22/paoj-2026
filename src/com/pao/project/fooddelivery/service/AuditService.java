package com.pao.project.fooddelivery.service;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class AuditService {

    private static AuditService instance;
    private static final String FILE = "audit.csv";

    private AuditService() {
    }

    public static synchronized AuditService getInstance() {
        if (instance == null) {
            instance = new AuditService();
        }
        return instance;
    }

    public synchronized void log(String actiune) {
        try (FileWriter fw = new FileWriter(FILE, true)) {
            fw.write(actiune + "," + LocalDateTime.now() + System.lineSeparator());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
