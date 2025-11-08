package Tarea03;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.StandardOpenOption;
import java.util.regex.*;
import Tarea03.Token.Tipos;;

public class Main {

	public static void main(String[] args) {
		 String filePath = "C:/tools/dev/java-m1/Compiladores_Tarea03/src/fuente.txt";
	        String outputFilePath = "C:/tools/dev/java-m1/Compiladores_Tarea03/src/salida.xml";

	        try {
	            String entrada = Files.readString(Paths.get(filePath));
	            ArrayList<Token> tokens = lex(entrada);

	            Parser parser = new Parser(tokens);
	            parser.parse();

	            String xmlOutput = parser.getXmlOutput();
	            Files.write(Paths.get(outputFilePath), xmlOutput.getBytes(), StandardOpenOption.CREATE);

	            System.out.println("Traducción completada correctamente. Archivo: " + outputFilePath);
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
	    }

	    private static ArrayList<Token> lex(String entrada) {
	        final ArrayList<Token> tokens = new ArrayList<>();
	        final String tokenPatterns =
	                "\\{|\\}|\\[|\\]|,|:|\"(?:\\\\.|[^\"\\\\])*\"|-?[0-9]+(\\.[0-9]+)?([eE][+-]?[0-9]+)?|true|false|null";

	        Pattern patron = Pattern.compile(tokenPatterns);
	        Matcher matcher = patron.matcher(entrada);

	        while (matcher.find()) {
	            String texto = matcher.group();
	            boolean flag = false;

	            for (Tipos tipoToken : Tipos.values()) {
	                if (tipoToken.patron == null) continue;
	                if (texto.matches(tipoToken.patron)) {
	                    Token token = new Token();
	                    token.setTipo(tipoToken);
	                    token.setValue(texto);
	                    tokens.add(token);
	                    flag = true;
	                    break;
	                }
	            }

	            if (!flag) throw new RuntimeException("Token inválido: " + texto);
	        }

	        Token eof = new Token();
	        eof.setTipo(Tipos.EOF);
	        eof.setValue("EOF");
	        tokens.add(eof);

	        return tokens;
	    }
}


