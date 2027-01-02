package com.ecoembes.client.service;

import java.time.LocalDate;

public class SmokeTestClient {
    public static void main(String[] args) {
        EcoembesApiClient api = new EcoembesApiClient();
        try {
            // 1. Login
            String token = api.login("empleado@ecoembes.com", "123456");
            System.out.println("Login OK. Token: " + token);

            // 2. Probar ambas plantas
            LocalDate fecha = LocalDate.now();
            System.out.println("PL-01 (HTTP): " + api.getPlantCapacity("PL-01", fecha));
            System.out.println("PL-02 (TCP):  " + api.getPlantCapacity("PL-02", fecha));

            // 3. Logout
            api.logout();
            System.out.println("Logout OK.");
        } catch (ApiException e) {
            System.err.println("Error [" + e.getStatusCode() + "]: " + e.getMessage());
        }
    }
}