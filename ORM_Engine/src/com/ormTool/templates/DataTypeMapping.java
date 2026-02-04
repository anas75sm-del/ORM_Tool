package com.ormTool.templates;

public class DataTypeMapping {
	public static String mapTypestoSql(String type) {
		if(type.equals("class java.lang.String")) {
			return "VARCHAR(130)";
		}
		else if(type.equals("int")) {
			return "INT";
		}
		else if(type.equals("boolean")){
			return "BOOLEAN";
		}
		else {
			return "";
		}
		
	}
	
	public static String mapTypestoJava(String type) {
		if(type.equals("VARCHAR(130)")) {
			return "class java.lang.String";
		}
		else if(type.equals("INT")) {
			return "int";
		}
		else if(type.equals("BOOLEAN")){
			return "boolean";
		}
		else {
			return "";
		}
		
	}

}
