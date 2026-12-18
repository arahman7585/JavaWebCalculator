
package com.example.calculator;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/calculate")
public class CalculatorServlet extends HttpServlet {

    private final Calculator calculator = new Calculator();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        try {
            double a = Double.parseDouble(
                    request.getParameter("a"));

            double b = Double.parseDouble(
                    request.getParameter("b"));

            String operation =
                    request.getParameter("operation");

            double result;

            switch (operation) {

                case "add":
                    result = calculator.add(a, b);
                    break;

                case "subtract":
                    result = calculator.subtract(a, b);
                    break;

                case "multiply":
                    result = calculator.multiply(a, b);
                    break;

                case "divide":
                    result = calculator.divide(a, b);
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Invalid operation");
            }

            response.getWriter().println(result);

        } catch (IllegalArgumentException e) {

            response.setStatus(
                    HttpServletResponse.SC_BAD_REQUEST);

            response.getWriter().println(e.getMessage());
        }
    }
}
