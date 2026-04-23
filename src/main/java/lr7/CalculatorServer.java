package lr7;

import java.io.*;
import java.net.*;

public class CalculatorServer {

    private static final int PORT = 12345;

    public static void main(String[] args) {
        System.out.println("Сервер запущен на порту " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Подключился клиент: " + clientSocket.getInetAddress());
                handleClient(clientSocket);
            }
        } catch (IOException e) {
            System.err.println("Ошибка в работе сервера: " + e.getMessage());
        }
    }

    private static void handleClient(Socket clientSocket) {
        try (clientSocket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(clientSocket.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(clientSocket.getOutputStream(), java.nio.charset.StandardCharsets.UTF_8), true)) {

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                System.out.println("Получено от клиента: " + inputLine);
                String response = evaluateExpression(inputLine);
                out.println(response);
            }

            System.out.println("Клиент отключился: " + clientSocket.getInetAddress());

        } catch (IOException e) {
            System.err.println("Ошибка при обработке клиента: " + e.getMessage());
        }
    }

    private static String evaluateExpression(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return "Ошибка: пустое выражение";
        }

        String[] tokens = expression.trim().split("\\s+");

        if (tokens.length != 3) {
            return "Ошибка: неверный формат. Используйте: число оператор число (например, 2 + 3)";
        }

        int a, b;
        try {
            a = Integer.parseInt(tokens[0]);
            b = Integer.parseInt(tokens[2]);
        } catch (NumberFormatException e) {
            return "Ошибка: операнды должны быть целыми числами";
        }

        String operator = tokens[1];
        int result;

        switch (operator) {
            case "+":
                result = a + b;
                break;
            case "-":
                result = a - b;
                break;
            case "*":
                result = a * b;
                break;
            case "/":
                if (b == 0) {
                    return "Ошибка: деление на ноль";
                }
                result = a / b;
                break;
            default:
                return "Ошибка: неподдерживаемый оператор. Поддерживаются: +, -, *, /";
        }

        return String.valueOf(result);
    }
}