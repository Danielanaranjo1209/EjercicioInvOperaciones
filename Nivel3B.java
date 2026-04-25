/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.or_tools;



import com.google.ortools.Loader;
import com.google.ortools.linearsolver.*;

public class Nivel3B {

       public static void main(String[] args) {
        Loader.loadNativeLibraries();

        // Crear solver
        MPSolver solver = MPSolver.createSolver("GLOP");

        String[] productos = {"A", "B"};
        int[] periodos = {1, 2, 3};

        // Parámetros
        double[][] demanda = {
            {50, 60, 40}, // A
            {30, 20, 50}  // B
        };

        double[] costoProd = {4, 5};
        double[] costoInv = {1, 2};

        double capacidad = 100;

        double[] invInicial = {10, 5};

        // Variables
        MPVariable[][] x = new MPVariable[2][3];
        MPVariable[][] I = new MPVariable[2][3];

        for (int k = 0; k < 2; k++) {
            for (int t = 0; t < 3; t++) {
               x[k][t] = solver.makeNumVar(0, Double.POSITIVE_INFINITY, "x_" + k + "_" + t);
               I[k][t] = solver.makeNumVar(0, Double.POSITIVE_INFINITY, "I_" + k + "_" + t);
            }
        }

        // Función objetivo
        MPObjective obj = solver.objective();

        for (int k = 0; k < 2; k++) {
            for (int t = 0; t < 3; t++) {
                obj.setCoefficient(x[k][t], costoProd[k]);
                obj.setCoefficient(I[k][t], costoInv[k]);
            }
        }

        obj.setMinimization();

        // Restricciones de balance
        for (int k = 0; k < 2; k++) {
            for (int t = 0; t < 3; t++) {
                MPConstraint constraint = solver.makeConstraint(demanda[k][t], demanda[k][t]);

                if (t == 0) {
                    constraint.setCoefficient(x[k][t], 1);
                    constraint.setCoefficient(I[k][t], -1);
                    constraint.setBounds(demanda[k][t] - invInicial[k], demanda[k][t] - invInicial[k]);
                } else {
                    constraint.setCoefficient(x[k][t], 1);
                    constraint.setCoefficient(I[k][t], -1);
                    constraint.setCoefficient(I[k][t-1], 1);
                }
            }
        }

        // Restricción de capacidad
        for (int t = 0; t < 3; t++) {
            MPConstraint cap = solver.makeConstraint(0, capacidad);
            cap.setCoefficient(x[0][t], 1);
            cap.setCoefficient(x[1][t], 1);
        }

        // Resolver
        MPSolver.ResultStatus resultStatus = solver.solve();

        if (resultStatus == MPSolver.ResultStatus.OPTIMAL) {
            System.out.println("Costo total = " + obj.value());

            for (int k = 0; k < 2; k++) {
                for (int t = 0; t < 3; t++) {
                    System.out.println("Produccion [" + k + "," + t + "] = " + x[k][t].solutionValue());
                    System.out.println("Inventario [" + k + "," + t + "] = " + I[k][t].solutionValue());
                }
            }
        } else {
            System.out.println("No se encontró solución óptima.");
        }
    }
}