package lr7;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class CalculatorServer {

    private static final int PORT = 12345;

    public static void main(String[] args) {
        System.out.println("Сервер запущен на порту " + PORT);
        System.out.println("1 - 2machete, 2 - mininils, 3 - sergo, 4 - nff, 5 - ansty, 6 - man");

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
                     new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true)) {

            out.println("Выберите режим (1-6):");
            String modeLine = in.readLine();
            if (modeLine == null) return;

            int mode;
            try {
                mode = Integer.parseInt(modeLine.trim());
                if (mode < 1 || mode > 6) {
                    out.println("Неверный режим. Отключение.");
                    return;
                }
            } catch (NumberFormatException e) {
                out.println("Неверный режим. Отключение.");
                return;
            }

            out.println("Режим " + mode + " выбран. Вводите строки:");

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                String response;
                switch (mode) {
                    case 1:
                        response = evaluateExpression(inputLine);
                        break;
                    case 2:
                        response = calculateNoSpaces(inputLine);
                        break;
                    case 3:
                        response = inputLine.isEmpty() ? "" : "OK: " + inputLine;
                        break;
                    case 4:
                        response = "ЭХО (перевернуто): " + new StringBuilder(inputLine).reverse().toString();
                        break;
                    case 5:
                        response = "ЭХО: " + inputLine.toUpperCase();
                        break;
                    case 6:
                        response = countWordsResponse(inputLine);
                        break;
                    default:
                        response = "Неизвестный режим";
                }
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

    private static String calculateNoSpaces(String expr) {
        expr = expr.trim().replaceAll("\\s+", "");
        if (expr.isEmpty()) {
            return "Ошибка: пустое выражение";
        }
        char op = 0;
        int pos = -1;
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '+' || c == '-' || c == '*' || c == '/') {
                op = c;
                pos = i;
                break;
            }
        }
        if (op == 0 || pos == 0 || pos == expr.length() - 1) {
            return "Ошибка: неверный формат (пример: 2+3)";
        }
        try {
            int a = Integer.parseInt(expr.substring(0, pos));
            int b = Integer.parseInt(expr.substring(pos + 1));
            int result;
            switch (op) {
                case '+': result = a + b; break;
                case '-': result = a - b; break;
                case '*': result = a * b; break;
                case '/':
                    if (b == 0) return "Ошибка: деление на ноль";
                    result = a / b;
                    break;
                default: return "Ошибка: неизвестная операция";
            }
            return String.valueOf(result);
        } catch (NumberFormatException e) {
            return "Ошибка: введите целые числа";
        }
    }

    private static String countWordsResponse(String text) {
        int wordCount = countWords(text);
        return text + " [" + wordCount + " words]";
    }

    private static int countWords(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }

        String[] words = text.trim().split("\\s+");

        if (words.length == 1 && words[0].isEmpty()) {
            return 0;
        }

        return words.length;
    }
}