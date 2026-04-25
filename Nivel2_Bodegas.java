
package com.mycompany.or_tools;

// Importa las librerías de OR-Tools
import com.google.ortools.Loader;
import com.google.ortools.linearsolver.*;

public class Nivel2_Bodegas {

        public static void main(String[] args) {
        Loader.loadNativeLibraries();

        // =========================
        // SOLVER (MILP)
        // =========================
        MPSolver solver = MPSolver.createSolver("CBC");

        // =========================
        // CONJUNTOS
        // =========================
        int I = 3; // Municipios
        int J = 4; // Bodegas

        // =========================
        // PARÁMETROS
        // =========================
        double[] F = {150, 180, 160, 140};
        double[] C = {70, 80, 60, 90};
        double[] D = {40, 50, 30};

        double[][] c = {
            {4, 6, 5, 7},
            {5, 4, 6, 5},
            {6, 5, 4, 3}
        };

        double B = 400; // presupuesto
        double Q = 130; // flujo máximo
        int K = 2;      // máximo bodegas

        // =========================
        // VARIABLES
        // =========================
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

        // =========================
        // FUNCIÓN OBJETIVO
        // =========================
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

        // =========================
        // RESTRICCIONES
        // =========================

        // 1. Demanda
        for (int i = 0; i < I; i++) {
            MPConstraint demanda = solver.makeConstraint(D[i], D[i]);
            for (int j = 0; j < J; j++) {
                demanda.setCoefficient(x[i][j], 1);
            }
        }

        // 2. Capacidad (CORRECTA)
        for (int j = 0; j < J; j++) {
        MPConstraint capacidad = solver.makeConstraint(Double.NEGATIVE_INFINITY, 0);
        for (int i = 0; i < I; i++) {
            capacidad.setCoefficient(x[i][j], 1);
        }
        capacidad.setCoefficient(y[j], -C[j]);
        }

        // 3. Presupuesto
        MPConstraint presupuesto = solver.makeConstraint(0, B);
        for (int j = 0; j < J; j++) {
            presupuesto.setCoefficient(y[j], F[j]);
        }

        // 4. Flujo máximo
        MPConstraint flujo = solver.makeConstraint(0, Q);
        for (int i = 0; i < I; i++) {
            for (int j = 0; j < J; j++) {
                flujo.setCoefficient(x[i][j], 1);
            }
        }

        // 5. Número máximo de bodegas
        MPConstraint numBodegas = solver.makeConstraint(0, K);
        for (int j = 0; j < J; j++) {
            numBodegas.setCoefficient(y[j], 1);
        }

        // =========================
        // SOLUCIÓN
        // =========================
        MPSolver.ResultStatus status = solver.solve();

        // =========================
        // RESULTADOS
        // =========================
        if (status == MPSolver.ResultStatus.OPTIMAL) {

            System.out.println("Estado: Óptimo");
            System.out.println("Costo mínimo: " + obj.value());

            // ✔ Bodegas abiertas (corregido)
            System.out.println("\nBodegas abiertas:");
            for (int j = 0; j < J; j++) {
                if (y[j].solutionValue() > 0.5) {
                    System.out.println("Bodega " + j);
                }
            }

            // ✔ Distribución
            System.out.println("\nDistribución:");
            for (int i = 0; i < I; i++) {
                for (int j = 0; j < J; j++) {
                    if (x[i][j].solutionValue() > 1e-6) {
                        System.out.println("Municipio " + i +
                                " recibe " + x[i][j].solutionValue() +
                                " desde Bodega " + j);
                    }
                }
            }

        } else {
            System.out.println("No se encontró solución óptima.");
        }
    }
}