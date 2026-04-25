/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.or_tools;

import com.google.ortools.Loader; // Carga librerías nativas de OR-Tools
import com.google.ortools.linearsolver.*; // Importa clases del solver

public class Nivel1_Ej1 {
  public static void main(String[] args) {

    Loader.loadNativeLibraries(); // Activa OR-Tools

    MPSolver solver = MPSolver.createSolver("GLOP"); // Solver LP

    // ================= VARIABLES =================

    MPVariable x1 = solver.makeNumVar(0, 30, "canastos"); 
    // x1 = cantidad de canastos (máx 30)

    MPVariable x2 = solver.makeNumVar(0, 20, "mochilas"); 
    // x2 = cantidad de mochilas (máx 20)

    // ================= RESTRICCIONES =================

    MPConstraint r1 = solver.makeConstraint(0, 240); 
    // Restricción de mano de obra

    r1.setCoefficient(x1, 4); // cada canasto usa 4 horas
    r1.setCoefficient(x2, 6); // cada mochila usa 6 horas

    MPConstraint r2 = solver.makeConstraint(0, 120); 
    // Restricción materia prima

    r2.setCoefficient(x1, 2); // 2 kg por canasto
    r2.setCoefficient(x2, 3); // 3 kg por mochila

    MPConstraint r3 = solver.makeConstraint(0, 40); 
    // Restricción sostenibilidad Cauca

    r3.setCoefficient(x1, 1);
    r3.setCoefficient(x2, 1);

    // ================= FUNCIÓN OBJETIVO =================

    MPObjective obj = solver.objective();

    obj.setCoefficient(x1, 18000); // utilidad canastos
    obj.setCoefficient(x2, 25000); // utilidad mochilas

    obj.setMaximization(); // maximizar utilidad

    solver.solve(); // resolver

    // ================= RESULTADOS =================

    System.out.println("Canastos: " + x1.solutionValue());
    System.out.println("Mochilas: " + x2.solutionValue());
    System.out.println("Utilidad: " + obj.value());
  }
}
