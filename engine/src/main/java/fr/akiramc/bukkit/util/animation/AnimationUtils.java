package fr.akiramc.bukkit.util.animation;

import java.util.function.Function;

public class AnimationUtils {

    public static Function<Double, Double> parseDouble(String expr) {
        ExpressionParser parser = new ExpressionParser(expr);
        Node root = parser.parseExpression();
        parser.expectEndOfInput();
        return root::eval;
    }

    private enum TokenType {
        NUMBER,
        PLUS, MINUS, MUL, DIV,
        LPAREN, RPAREN,
        MATH, SIN, COS,
        QUERY_ANIM_TIME,
        END
    }

    private static class Token {
        TokenType type;
        String text;

        Token(TokenType type, String text) {
            this.type = type;
            this.text = text;
        }

        public String toString() {
            return type + "(" + text + ")";
        }
    }

    private static class ExpressionParser {

        private final String input;
        private int pos = 0;
        private Token currentToken;

        private ExpressionParser(String input) {
            this.input = input;
            nextToken();
        }

        private boolean isAlpha(char c) {
            return Character.isLetter(c) || c == '_';
        }

        private boolean isDigit(char c) {
            return Character.isDigit(c);
        }

        private void nextToken() {
            skipWhitespace();
            if (pos >= input.length()) {
                currentToken = new Token(TokenType.END, "");
                return;
            }

            char c = input.charAt(pos);

            if (c == '+') {
                pos++;
                currentToken = new Token(TokenType.PLUS, "+");
                return;
            }
            if (c == '-') {
                pos++;
                currentToken = new Token(TokenType.MINUS, "-");
                return;
            }
            if (c == '*') {
                pos++;
                currentToken = new Token(TokenType.MUL, "*");
                return;
            }
            if (c == '/') {
                pos++;
                currentToken = new Token(TokenType.DIV, "/");
                return;
            }
            if (c == '(') {
                pos++;
                currentToken = new Token(TokenType.LPAREN, "(");
                return;
            }
            if (c == ')') {
                pos++;
                currentToken = new Token(TokenType.RPAREN, ")");
                return;
            }

            if (isDigit(c)) {
                int start = pos;
                while (pos < input.length() && isDigit(input.charAt(pos))) {
                    pos++;
                }
                String numStr = input.substring(start, pos);
                currentToken = new Token(TokenType.NUMBER, numStr);
                return;
            }

            if (isAlpha(c)) {
                int start = pos;
                while (pos < input.length() && (isAlpha(input.charAt(pos)) || input.charAt(pos) == '.')) {
                    pos++;
                }
                String ident = input.substring(start, pos);

                switch (ident) {
                    case "query.anim_time" -> {
                        currentToken = new Token(TokenType.QUERY_ANIM_TIME, ident);
                        return;
                    }
                    case "math.sin" -> {
                        currentToken = new Token(TokenType.SIN, "sin");
                        return;
                    }
                    case "math.cos" -> {
                        currentToken = new Token(TokenType.COS, "cos");
                        return;
                    }
                    case "math" -> throw new RuntimeException("Expected math.sin or math.cos, got: " + ident);
                    default -> throw new RuntimeException("Unknown identifier: " + ident);
                }
            }

            throw new RuntimeException("Unexpected character: " + c);
        }

        private void skipWhitespace() {
            while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) {
                pos++;
            }
        }

        private void consume(TokenType expected) {
            if (currentToken.type == expected) {
                nextToken();
            } else {
                throw new RuntimeException("Expected " + expected + " but got " + currentToken);
            }
        }

        private void expectEndOfInput() {
            if (currentToken.type != TokenType.END) {
                throw new RuntimeException("Extra input after valid expression: " + currentToken);
            }
        }

        private Node parseExpression() {
            Node left = parseTerm();
            while (currentToken.type == TokenType.PLUS || currentToken.type == TokenType.MINUS) {
                Token op = currentToken;
                nextToken();
                Node right = parseTerm();
                if (op.type == TokenType.PLUS) {
                    left = new AddNode(left, right);
                } else {
                    left = new SubNode(left, right);
                }
            }
            return left;
        }

        private Node parseTerm() {
            Node left = parseFactor();
            while (currentToken.type == TokenType.MUL || currentToken.type == TokenType.DIV) {
                Token op = currentToken;
                nextToken();
                Node right = parseFactor();
                if (op.type == TokenType.MUL) {
                    left = new MulNode(left, right);
                } else {
                    left = new DivNode(left, right);
                }
            }
            return left;
        }

        private Node parseFactor() {
            // handle unary minus
            if (currentToken.type == TokenType.MINUS) {
                consume(TokenType.MINUS);
                Node factor = parseFactor();
                return new NegNode(factor);
            }

            switch (currentToken.type) {
                case NUMBER:
                    Node numNode = new NumberNode(Integer.parseInt(currentToken.text));
                    nextToken();
                    return numNode;
                case QUERY_ANIM_TIME:
                    nextToken();
                    return new AnimTimeNode();
                case LPAREN:
                    consume(TokenType.LPAREN);
                    Node expr = parseExpression();
                    consume(TokenType.RPAREN);
                    return expr;
                case SIN:
                    consume(TokenType.SIN);
                    consume(TokenType.LPAREN);
                    Node sinExpr = parseExpression();
                    consume(TokenType.RPAREN);
                    return new SinNode(sinExpr);
                case COS:
                    consume(TokenType.COS);
                    consume(TokenType.LPAREN);
                    Node cosExpr = parseExpression();
                    consume(TokenType.RPAREN);
                    return new CosNode(cosExpr);
                default:
                    throw new RuntimeException("Unexpected token in factor: " + currentToken);
            }
        }
    }

    interface Node {
        double eval(double animTime);
    }

    static class NumberNode implements Node {
        private final double value;

        NumberNode(double value) {
            this.value = value;
        }

        public double eval(double animTime) {
            return value;
        }
    }

    static class AnimTimeNode implements Node {
        public double eval(double animTime) {
            return animTime;
        }
    }

    static class AddNode implements Node {
        private final Node left, right;

        AddNode(Node left, Node right) {
            this.left = left;
            this.right = right;
        }

        public double eval(double animTime) {
            return left.eval(animTime) + right.eval(animTime);
        }
    }

    static class SubNode implements Node {
        private final Node left, right;

        SubNode(Node left, Node right) {
            this.left = left;
            this.right = right;
        }

        public double eval(double animTime) {
            return left.eval(animTime) - right.eval(animTime);
        }
    }

    static class MulNode implements Node {
        private final Node left, right;

        MulNode(Node left, Node right) {
            this.left = left;
            this.right = right;
        }

        public double eval(double animTime) {
            return left.eval(animTime) * right.eval(animTime);
        }
    }

    static class DivNode implements Node {
        private final Node left, right;

        DivNode(Node left, Node right) {
            this.left = left;
            this.right = right;
        }

        public double eval(double animTime) {
            return left.eval(animTime) / right.eval(animTime);
        }
    }

    static class NegNode implements Node {
        private final Node expr;

        NegNode(Node expr) {
            this.expr = expr;
        }

        public double eval(double animTime) {
            return -expr.eval(animTime);
        }
    }

    static class SinNode implements Node {
        private final Node expr;

        SinNode(Node expr) {
            this.expr = expr;
        }

        public double eval(double animTime) {
            double degrees = expr.eval(animTime);
            double radians = Math.toRadians(degrees);
            return Math.sin(radians);
        }
    }

    static class CosNode implements Node {
        private final Node expr;

        CosNode(Node expr) {
            this.expr = expr;
        }

        public double eval(double animTime) {
            double degrees = expr.eval(animTime);
            double radians = Math.toRadians(degrees);
            return Math.cos(radians);
        }
    }
}
