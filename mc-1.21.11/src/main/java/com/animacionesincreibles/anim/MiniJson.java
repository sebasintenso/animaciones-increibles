package com.animacionesincreibles.anim;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lector JSON mínimo (sin dependencias). Devuelve Map, List, Double, String, Boolean o null. */
public final class MiniJson {
    private final String s;
    private int p;

    private MiniJson(String s) {
        this.s = s;
    }

    public static Object parse(String text) {
        if (text.startsWith("\uFEFF")) text = text.substring(1);
        MiniJson j = new MiniJson(text);
        j.ws();
        Object v = j.value();
        j.ws();
        if (j.p != j.s.length()) throw j.err("texto sobrante");
        return v;
    }

    private IllegalArgumentException err(String msg) {
        return new IllegalArgumentException("JSON inválido en la posición " + p + ": " + msg);
    }

    private void ws() {
        while (p < s.length()) {
            char c = s.charAt(p);
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                p++;
            } else if (c == '/' && p + 1 < s.length() && s.charAt(p + 1) == '/') {
                while (p < s.length() && s.charAt(p) != '\n') p++;
            } else if (c == '/' && p + 1 < s.length() && s.charAt(p + 1) == '*') {
                int end = s.indexOf("*/", p + 2);
                p = end < 0 ? s.length() : end + 2;
            } else {
                break;
            }
        }
    }

    private Object value() {
        if (p >= s.length()) throw err("fin inesperado");
        char c = s.charAt(p);
        switch (c) {
            case '{': return object();
            case '[': return array();
            case '"': return string();
            case 't': expect("true"); return Boolean.TRUE;
            case 'f': expect("false"); return Boolean.FALSE;
            case 'n': expect("null"); return null;
            default: return number();
        }
    }

    private void expect(String word) {
        if (!s.startsWith(word, p)) throw err("se esperaba " + word);
        p += word.length();
    }

    private Map<String, Object> object() {
        Map<String, Object> m = new LinkedHashMap<>();
        p++; // {
        ws();
        if (s.charAt(p) == '}') { p++; return m; }
        while (true) {
            ws();
            if (s.charAt(p) != '"') throw err("se esperaba una clave");
            String k = string();
            ws();
            if (s.charAt(p) != ':') throw err("se esperaba ':'");
            p++;
            ws();
            m.put(k, value());
            ws();
            char c = s.charAt(p++);
            if (c == '}') return m;
            if (c != ',') throw err("se esperaba ',' o '}'");
        }
    }

    private List<Object> array() {
        List<Object> l = new ArrayList<>();
        p++; // [
        ws();
        if (s.charAt(p) == ']') { p++; return l; }
        while (true) {
            ws();
            l.add(value());
            ws();
            char c = s.charAt(p++);
            if (c == ']') return l;
            if (c != ',') throw err("se esperaba ',' o ']'");
        }
    }

    private String string() {
        StringBuilder sb = new StringBuilder();
        p++; // "
        while (true) {
            if (p >= s.length()) throw err("cadena sin cerrar");
            char c = s.charAt(p++);
            if (c == '"') return sb.toString();
            if (c != '\\') { sb.append(c); continue; }
            char e = s.charAt(p++);
            switch (e) {
                case 'n': sb.append('\n'); break;
                case 't': sb.append('\t'); break;
                case 'r': sb.append('\r'); break;
                case 'b': sb.append('\b'); break;
                case 'f': sb.append('\f'); break;
                case 'u':
                    sb.append((char) Integer.parseInt(s.substring(p, p + 4), 16));
                    p += 4;
                    break;
                default: sb.append(e);
            }
        }
    }

    private Double number() {
        int start = p;
        while (p < s.length() && "+-0123456789.eE".indexOf(s.charAt(p)) >= 0) p++;
        if (start == p) throw err("valor inesperado '" + s.charAt(p) + "'");
        return Double.valueOf(s.substring(start, p));
    }
}
