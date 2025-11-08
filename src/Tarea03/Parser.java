package Tarea03;
import java.util.ArrayList;
import java.util.Iterator;

public class Parser {
	 private Iterator<Token> tokens;
	    private Token currentToken;
	    private final StringBuilder xmlOutput = new StringBuilder();
	    private int indentLevel = 0;

	    public Parser(ArrayList<Token> tokens) {
	        this.tokens = tokens.iterator();
	        advance();
	    }

	    public String getXmlOutput() { return xmlOutput.toString(); }

	    public void parse() {
	        try {
	            parseValue(); // raíz
	            if (currentToken.getTipo() != Token.Tipos.EOF)
	                throw new RuntimeException("Símbolos inesperados después del final del JSON.");
	        } catch (RuntimeException e) {
	            System.err.println("❌ " + e.getMessage());
	        }
	    }

	    private void parseValue() {
	        switch (currentToken.getTipo()) {
	            case L_LLAVE -> parseObject();
	            case L_CORCHETE -> parseArray(null);
	            case LITERAL_CADENA, LITERAL_NUM, PR_TRUE, PR_FALSE, PR_NULL -> {
	                appendIndented(currentToken.getValue());
	                advance();
	            }
	            default -> throw new RuntimeException("Valor inesperado en JSON: " + currentToken.getTipo());
	        }
	    }

	    private void parseObject() {
	        match(Token.Tipos.L_LLAVE);
	        if (currentToken.getTipo() != Token.Tipos.R_LLAVE) parseMembers();
	        match(Token.Tipos.R_LLAVE);
	    }

	    private void parseMembers() {
	        parsePair();
	        while (currentToken.getTipo() == Token.Tipos.COMA) {
	            match(Token.Tipos.COMA);
	            parsePair();
	        }
	    }

	    private void parsePair() {
	        if (currentToken.getTipo() != Token.Tipos.LITERAL_CADENA)
	            throw new RuntimeException("Se esperaba una cadena como clave de objeto.");

	        String key = currentToken.getValue().replace("\"", "");
	        match(Token.Tipos.LITERAL_CADENA);
	        match(Token.Tipos.DOS_PUNTOS);

	        appendIndented("<" + key + ">");
	        indentLevel++;
	        parseAttributeValue(key);
	        indentLevel--;
	        appendIndented("</" + key + ">");
	    }

	    private void parseAttributeValue(String key) {
	        switch (currentToken.getTipo()) {
	            case L_LLAVE -> parseObject();
	            case L_CORCHETE -> parseArray(key);
	            case LITERAL_CADENA, LITERAL_NUM, PR_TRUE, PR_FALSE, PR_NULL -> {
	                appendIndented(currentToken.getValue());
	                advance();
	            }
	            default -> throw new RuntimeException("Valor no válido para la clave " + key);
	        }
	    }

	    private void parseArray(String parentKey) {
	        match(Token.Tipos.L_CORCHETE);
	        if (currentToken.getTipo() == Token.Tipos.R_CORCHETE) {
	            appendIndented("<" + (parentKey != null ? parentKey : "item") + "/>");
	            match(Token.Tipos.R_CORCHETE);
	            return;
	        }

	        appendIndented("<" + (parentKey != null ? parentKey : "item") + ">");
	        indentLevel++;

	        parseValue();
	        while (currentToken.getTipo() == Token.Tipos.COMA) {
	            match(Token.Tipos.COMA);
	            parseValue();
	        }

	        indentLevel--;
	        appendIndented("</" + (parentKey != null ? parentKey : "item") + ">");
	        match(Token.Tipos.R_CORCHETE);
	    }

	    private void match(Token.Tipos expected) {
	        if (currentToken.getTipo() == expected) {
	            advance();
	        } else {
	            System.err.println(" Error: Se esperaba " + expected + " pero se encontró " + currentToken.getTipo());
	            panicMode();
	        }
	    }

	    private void advance() {
	        if (tokens.hasNext()) currentToken = tokens.next();
	        else {
	            currentToken = new Token();
	            currentToken.setTipo(Token.Tipos.EOF);
	        }
	    }

	    private void appendIndented(String text) {
	        xmlOutput.append("  ".repeat(Math.max(0, indentLevel)))
	                 .append(text)
	                 .append("\n");
	    }

	    private void panicMode() {
	        while (tokens.hasNext()) {
	            advance();
	            if (currentToken.getTipo() == Token.Tipos.COMA ||
	                currentToken.getTipo() == Token.Tipos.R_LLAVE ||
	                currentToken.getTipo() == Token.Tipos.R_CORCHETE ||
	                currentToken.getTipo() == Token.Tipos.EOF)
	                break;
	        }
	    }

}
