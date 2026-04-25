/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.or_tools;

import com.google.ortools.Loader;
import com.google.ortools.linearsolver.*;

public class Nivel1_Ej2 {
  public static void main(String[] args) {

    Loader.loadNativeLibraries();

    MPSolver solver = MPSolver.createSolver("GLOP");

    // VARIABLES
    MPVariable xA = solver.makeNumVar(0, Double.POSITIVE_INFINITY, "A");
    MPVariable xB = solver.makeNumVar(0, Double.POSITIVE_INFINITY, "B");

    // Capacidad total
    MPConstraint r1 = solver.makeConstraint(0, 100);
    r1.setCoefficient(xA, 1);
    r1.setCoefficient(xB, 1);

    // Restricción transporte
    MPConstraint r2 = solver.makeConstraint(0, 120);
    r2.setCoefficient(xA, 2);
    r2.setCoefficient(xB, 1);

    // Restricción Cauca (vía Panamericana)
    MPConstraint r3 = solver.makeConstraint(0, 40);
    r3.setCoefficient(xA, 1);

    // Función objetivo
    MPObjective obj = solver.objective();
    obj.setCoefficient(xA, 50000);
    obj.setCoefficient(xB, 40000);
    obj.setMaximization();

    solver.solve();

    System.out.println("A: " + xA.solutionValue());
    System.out.println("B: " + xB.solutionValue());
    System.out.println("Ganancia: " + obj.value());
  }
}


