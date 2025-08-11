package com.mukul.catalog.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mukul.catalog.Model.Point;
import org.springframework.stereotype.Service;

import java.io.File;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class PolynomialSolver {
    public List<Point> parseJson(String filePath) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(filePath));
        JsonNode keysNode = root.get("keys");
        int k = keysNode.get("k").asInt();

        List<Point> points = new ArrayList<>();
        Iterator<String> fieldNames = root.fieldNames();

        while (fieldNames.hasNext()) {
            String key = fieldNames.next();
            if (key.equals("keys")) continue;

            int x = Integer.parseInt(key);
            JsonNode entry = root.get(key);
            int base = Integer.parseInt(entry.get("base").asText());
            String value = entry.get("value").asText();

            long y = new BigInteger(value, base).longValue();
            points.add(new Point(x, y));
        }

        return points.subList(0, k);
    }

    public double[] solvePolynomial(List<Point> points, int degree) {
        int k = degree + 1;
        double[][] matrix = new double[k][k];
        double[] rhs = new double[k];

        for (int i = 0; i < k; i++) {
            Point p = points.get(i);
            for (int j = 0; j < k; j++) {
                matrix[i][j] = Math.pow(p.x, j);
            }
            rhs[i] = p.y;
        }

        return gaussianElimination(matrix, rhs);
    }

    private double[] gaussianElimination(double[][] a, double[] b) {
        int n = b.length;
        for (int i = 0; i < n; i++) {
            int max = i;
            for (int j = i + 1; j < n; j++) {
                if (Math.abs(a[j][i]) > Math.abs(a[max][i])) {
                    max = j;
                }
            }

            double[] temp = a[i]; a[i] = a[max]; a[max] = temp;
            double t = b[i]; b[i] = b[max]; b[max] = t;

            for (int j = i + 1; j < n; j++) {
                double factor = a[j][i] / a[i][i];
                b[j] -= factor * b[i];
                for (int k = i; k < n; k++) {
                    a[j][k] -= factor * a[i][k];
                }
            }
        }

        double[] x = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double sum = b[i];
            for (int j = i + 1; j < n; j++) {
                sum -= a[i][j] * x[j];
            }
            x[i] = sum / a[i][i];
        }
        return x;
    }

}
