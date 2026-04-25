/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.or_tools;

import com.google.ortools.Loader;
import com.google.ortools.linearsolver.*;

public class Nivel2_Ej2{
    public static void main(String[] args) {
        Loader.loadNativeLibraries();

        // Solver MILP
        MPSolver solver = MPSolver.createSolver("CBC");

        // ================= DATOS =================
        int I = 4;
        int J = 4;

        double[] F = {200, 180, 160, 150};
        double[] C = {70, 60, 80, 50};
        double[] D = {40, 30, 20, 10};

        double[][] c = {
            {4, 6, 5, 7},
            {5, 4, 6, 8},
            {6, 7, 3, 5},
            {8, 5, 4, 6}
        };

        // ================= VARIABLES =================
        MPVariable[][] x = new MPVariable[I][J];
        MPVariable[] y = new MPVariable[J];

        for (int j = 0; j < J; j++) {
            y[j] = solver.makeIntVar(0, 1, "y_" + j);
        }

        for (int i = 0; i < I; i++) {
            for (int j = 0; j < J; j++) {
                x[i][j] = solver.makeNumVar(0, Double.POSITIVE_INFINITY, "x_" + i + "_" + j);
            }
        }

        // ================= FUNCIÓN OBJETIVO =================
        MPObjective obj = solver.objective();

        for (int j = 0; j < J; j++) {
            obj.setCoefficient(y[j], F[j]);
        }

        for (int i = 0; i < I; i++) {
            for (int j = 0; j < J; j++) {
                obj.setCoefficient(x[i][j], c[i][j]);
            }
        }

        obj.setMinimization();

        // ================= RESTRICCIONES =================

        // Demanda
        for (int i = 0; i < I; i++) {
            MPConstraint demanda = solver.makeConstraint(D[i], D[i]);
            for (int j = 0; j < J; j++) {
                demanda.setCoefficient(x[i][j], 1);
            }
        }

        // Capacidad activada
        for (int j = 0; j < J; j++) {
            MPConstraint capacidad = solver.makeConstraint(Double.NEGATIVE_INFINITY, 0);
            for (int i = 0; i < I; i++) {
                capacidad.setCoefficient(x[i][j], 1);
            }
            capacidad.setCoefficient(y[j], -C[j]);
        }

        // Presupuesto ≤ 400
        MPConstraint presupuesto = solver.makeConstraint(Double.NEGATIVE_INFINITY, 400);
        for (int j = 0; j < J; j++) {
            presupuesto.setCoefficient(y[j], F[j]);
        }

        // Restricción lógica: y0 ≤ y1
        MPConstraint logica = solver.makeConstraint(Double.NEGATIVE_INFINITY, 0);
        logica.setCoefficient(y[0], 1);
        logica.setCoefficient(y[1], -1);

        // Flujo total ≤ 100
        MPConstraint flujo = solver.makeConstraint(Double.NEGATIVE_INFINITY, 100);
        for (int i = 0; i < I; i++) {
            for (int j = 0; j < J; j++) {
                flujo.setCoefficient(x[i][j], 1);
            }
        }

        // ================= SOLUCIÓN =================
        MPSolver.ResultStatus status = solver.solve();

        // ================= RESULTADOS =================
        if (status == MPSolver.ResultStatus.OPTIMAL) {

            System.out.println("\n🔹 RESULTADO NIVEL 2 - EJERCICIO 2 🔹");
            System.out.println("Costo total: " + obj.value());

            System.out.println("\n--- CENTROS ABIERTOS ---");
            for (int j = 0; j < J; j++) {
                if (y[j].solutionValue() > 0.5) {
                    System.out.println("Centro " + (j + 1) + " ABIERTO");
                }
            }

            System.out.println("\n--- DISTRIBUCIÓN ---");
            for (int j = 0; j < J; j++) {
                for (int i = 0; i < I; i++) {
                    if (x[i][j].solutionValue() > 1e-6) {
                        System.out.println("Centro " + (j + 1) +
                                " → Municipio " + (i + 1) +
                                ": " + x[i][j].solutionValue());
                    }
                }
            }

            // Validación
            double centrosAbiertos = 0;
            double presupuestoUsado = 0;
            double flujoTotal = 0;

            for (int j = 0; j < J; j++) {
                centrosAbiertos += y[j].solutionValue();
                presupuestoUsado += F[j] * y[j].solutionValue();
            }

            for (int i = 0; i < I; i++) {
                for (int j = 0; j < J; j++) {
                    flujoTotal += x[i][j].solutionValue();
                }
            }

            System.out.println("\n--- VALIDACIÓN ---");
            System.out.println("Centros abiertos: " + centrosAbiertos);
            System.out.println("Presupuesto usado: " + presupuestoUsado);
            System.out.println("Flujo total: " + flujoTotal);

        } else {
            System.out.println("No se encontró solución óptima.");
        }
    }
}