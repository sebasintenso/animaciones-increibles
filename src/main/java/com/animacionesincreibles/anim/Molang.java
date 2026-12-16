package com.animacionesincreibles.anim;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Evaluador de Molang (subconjunto que usan las animaciones de Bedrock).
 * Nota: math.sin / math.cos trabajan en GRADOS, igual que en Bedrock.
 */
public final class Molang {
    private Molang() {}

    public interface Env {
        double query(String name);
    }

    public interface Expr {
        double eval(Env env);
    }

    private interface Fn {
        double apply(double a, double b, double c);
    }

    public static Expr constant(double v) {
        return env -> v;
    }

    public static Expr compile(String source) {
        return new Parser(source).program();
    }

    private static final class Parser {
        private final String s;
        private int p;

        Parser(String src) {
            this.s = src.trim();
        }

        private IllegalArgumentException error(String msg) {
            return new IllegalArgumentException("Molang inválido (" + msg + ") en '" + s + "' posición " + p);
        }

        private char peekChar() {
            return p < s.length() ? s.charAt(p) : '\0';
        }

        private void ws() {
            while (p < s.length() && Character.isWhitespace(s.charAt(p))) p++;
        }

        private boolean accept(String tok) {
            ws();
            if (s.startsWith(tok, p)) {
                p += tok.length();
                return true;
            }
            return false;
        }

        Expr program() {
            ws();
            if (s.regionMatches(true, p, "return", 0, 6) && !isIdent(p + 6 < s.length() ? s.charAt(p + 6) : ' ')) {
                p += 6;
            }
            Expr e = ternary();
            ws();
            if (peekChar() == ';') { p++; ws(); }
            if (p < s.length()) throw error("texto inesperado");
            return e;
        }

        private Expr ternary() {
            Expr cond = or();
            if (accept("?")) {
                Expr a = ternary();
                if (!accept(":")) throw error("se esperaba ':'");
                Expr b = ternary();
                return env -> cond.eval(env) != 0 ? a.eval(env) : b.eval(env);
            }
            return cond;
        }

        private Expr or() {
            Expr l = and();
            while (accept("||")) {
                Expr a = l, b = and();
                l = env -> (a.eval(env) != 0 || b.eval(env) != 0) ? 1 : 0;
            }
            return l;
        }

        private Expr and() {
            Expr l = cmp();
            while (accept("&&")) {
                Expr a = l, b = cmp();
                l = env -> (a.eval(env) != 0 && b.eval(env) != 0) ? 1 : 0;
            }
            return l;
        }

        private Expr cmp() {
            Expr l = add();
            while (true) {
                Expr a = l;
                if (accept("<=")) { Expr b = add(); l = env -> a.eval(env) <= b.eval(env) ? 1 : 0; }
                else if (accept(">=")) { Expr b = add(); l = env -> a.eval(env) >= b.eval(env) ? 1 : 0; }
                else if (accept("==")) { Expr b = add(); l = env -> a.eval(env) == b.eval(env) ? 1 : 0; }
                else if (accept("!=")) { Expr b = add(); l = env -> a.eval(env) != b.eval(env) ? 1 : 0; }
                else if (accept("<")) { Expr b = add(); l = env -> a.eval(env) < b.eval(env) ? 1 : 0; }
                else if (accept(">")) { Expr b = add(); l = env -> a.eval(env) > b.eval(env) ? 1 : 0; }
                else return l;
            }
        }

        private Expr add() {
            Expr l = mul();
            while (true) {
                Expr a = l;
                if (accept("+")) { Expr b = mul(); l = env -> a.eval(env) + b.eval(env); }
                else if (accept("-")) { Expr b = mul(); l = env -> a.eval(env) - b.eval(env); }
                else return l;
            }
        }

        private Expr mul() {
            Expr l = unary();
            while (true) {
                Expr a = l;
                if (accept("*")) { Expr b = unary(); l = env -> a.eval(env) * b.eval(env); }
                else if (accept("/")) {
                    Expr b = unary();
                    l = env -> { double d = b.eval(env); return d == 0 ? 0 : a.eval(env) / d; };
                } else return l;
            }
        }

        private Expr unary() {
            if (accept("-")) { Expr e = unary(); return env -> -e.eval(env); }
            if (accept("+")) return unary();
            if (accept("!")) { Expr e = unary(); return env -> e.eval(env) == 0 ? 1 : 0; }
            return primary();
        }

        private static boolean isIdent(char c) {
            return Character.isLetterOrDigit(c) || c == '_' || c == '.';
        }

        private Expr primary() {
            ws();
            char c = peekChar();
            if (c == '(') {
                p++;
                Expr e = ternary();
                if (!accept(")")) throw error("falta ')'");
                return e;
            }
            if (Character.isDigit(c) || c == '.') {
                int start = p;
                while (p < s.length() && (Character.isDigit(s.charAt(p)) || s.charAt(p) == '.')) p++;
                double v = Double.parseDouble(s.substring(start, p));
                if (peekChar() == 'f' || peekChar() == 'F') p++;
                return constant(v);
            }
            if (Character.isLetter(c) || c == '_') {
                int start = p;
                while (p < s.length() && isIdent(s.charAt(p))) p++;
                String name = normalize(s.substring(start, p));
                ws();
                if (peekChar() == '(') {
                    p++;
                    List<Expr> args = new ArrayList<>();
                    ws();
                    if (peekChar() == ')') {
                        p++;
                    } else {
                        do { args.add(ternary()); } while (accept(","));
                        if (!accept(")")) throw error("falta ')' en la llamada a " + name);
                    }
                    return call(name, args);
                }
                return variable(name);
            }
            throw error("símbolo inesperado '" + c + "'");
        }

        private static String normalize(String raw) {
            String n = raw.toLowerCase(Locale.ROOT);
            if (n.startsWith("q.")) n = "query." + n.substring(2);
            else if (n.startsWith("m.")) n = "math." + n.substring(2);
            else if (n.startsWith("v.")) n = "variable." + n.substring(2);
            return n;
        }

        private Expr variable(String name) {
            switch (name) {
                case "math.pi": return constant(Math.PI);
                case "true": return constant(1);
                case "false": return constant(0);
                default: return env -> env.query(name);
            }
        }

        private Expr call(String name, List<Expr> args) {
            Fn fn = switch (name) {
                case "math.sin" -> (a, b, c) -> Math.sin(Math.toRadians(a));
                case "math.cos" -> (a, b, c) -> Math.cos(Math.toRadians(a));
                case "math.tan" -> (a, b, c) -> Math.tan(Math.toRadians(a));
                case "math.asin" -> (a, b, c) -> Math.toDegrees(Math.asin(a));
                case "math.acos" -> (a, b, c) -> Math.toDegrees(Math.acos(a));
                case "math.atan" -> (a, b, c) -> Math.toDegrees(Math.atan(a));
                case "math.atan2" -> (a, b, c) -> Math.toDegrees(Math.atan2(a, b));
                case "math.abs" -> (a, b, c) -> Math.abs(a);
                case "math.sqrt" -> (a, b, c) -> Math.sqrt(a);
                case "math.pow" -> (a, b, c) -> Math.pow(a, b);
                case "math.exp" -> (a, b, c) -> Math.exp(a);
                case "math.ln" -> (a, b, c) -> Math.log(a);
                case "math.min" -> (a, b, c) -> Math.min(a, b);
                case "math.max" -> (a, b, c) -> Math.max(a, b);
                case "math.clamp" -> (a, b, c) -> Math.max(b, Math.min(c, a));
                case "math.lerp" -> (a, b, c) -> a + (b - a) * c;
                case "math.floor" -> (a, b, c) -> Math.floor(a);
                case "math.ceil" -> (a, b, c) -> Math.ceil(a);
                case "math.round" -> (a, b, c) -> Math.rint(a);
                case "math.trunc" -> (a, b, c) -> a < 0 ? Math.ceil(a) : Math.floor(a);
                case "math.mod" -> (a, b, c) -> b == 0 ? 0 : a % b;
                case "math.random" -> (a, b, c) -> 0.5;
                default -> throw error("función no soportada: " + name);
            };
            Expr a0 = args.size() > 0 ? args.get(0) : constant(0);
            Expr a1 = args.size() > 1 ? args.get(1) : constant(0);
            Expr a2 = args.size() > 2 ? args.get(2) : constant(0);
            return env -> fn.apply(a0.eval(env), a1.eval(env), a2.eval(env));
        }
    }
}
