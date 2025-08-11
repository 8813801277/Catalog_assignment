package com.mukul.catalog.Controller;

import com.mukul.catalog.Model.Point;
import com.mukul.catalog.Service.PolynomialSolver;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CatalogController {


    @GetMapping("/solve")
    public String solve() {
        try {
            PolynomialSolver solver = new PolynomialSolver();
            List<Point> points = solver.parseJson("src/main/resources/root.json");
            int degree = points.size() - 1;

            double[] coefficients = solver.solvePolynomial(points, degree);
            return "Secret (C) = " + coefficients[0];
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

}
