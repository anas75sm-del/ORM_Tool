package com.ormTool.templates;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.ormTool.annotations.Table;
import com.ormTool.annotations.*;

import utils.MySqlDbUtil;

public class OrmTemplate<T> {
	
	Class<T> clazz;
	
	public OrmTemplate(Class<T> clazz) throws SQLException {
		this.clazz = clazz;
		this.CreateTable();
	}
	

	public boolean CreateTable() throws SQLException {
		
		String columnquery = "";
		if(clazz.isAnnotationPresent(Table.class)) {
			Table table = clazz.getAnnotation(Table.class);
			String tablename = table.name();
			Connection connection = MySqlDbUtil.getConnection();
			
			Field[] fields = clazz.getDeclaredFields();
			for(Field field: fields) {
				String col = "";
				if(field.isAnnotationPresent(Column.class)) {
					Column column = field.getAnnotation(Column.class);
					String columnName = column.name().toString();
					String datatype = field.getType().toString();
					String type = DataTypeMapping.mapTypestoSql(datatype);
					col = columnName+" "+type;
					if(field.isAnnotationPresent(Id.class)) {
						col += " primary key";
					}
					
					if(field.isAnnotationPresent(AutoIncrement.class)) {
						col += " auto_increment ";
					}
				}
				if(columnquery.length()>1 && col != "") {
					columnquery += ", "+col;
				}
				else {
					columnquery += col;
				}
				
			}
			
			System.out.println("Query :"+columnquery);
			
			String query = "Create Table If Not exists "+tablename+"("+columnquery+")";
			PreparedStatement pstmt = connection.prepareStatement(query);
			
			System.out.println(pstmt.toString());
			
			int affectedRows = pstmt.executeUpdate();

			connection.close();
			return true;
		}
		else {
			return false;
		}
	}

	
	
	
	
	
	
	
	public boolean save(T object) throws SQLException, IllegalArgumentException, IllegalAccessException {
		Class<?> clazz = object.getClass();
		
		String values= "";
		Connection connection = MySqlDbUtil.getConnection();
		if(clazz.isAnnotationPresent(Table.class)) {
			Table table = clazz.getAnnotation(Table.class);
			String tablename = table.name();
			Field[] fields = clazz.getDeclaredFields();
			String colname = "";
			
			for(Field field : fields) {
				field.setAccessible(true);
				String fieldName = field.getName();
				System.out.println(fieldName);
				if(field.isAnnotationPresent(Column.class) && !field.isAnnotationPresent(AutoIncrement.class)) {
					Column column = clazz.getAnnotation(Column.class);
					String columnname = field.getName();
					if(colname.length()<1) {
						colname += columnname;
					}
					else {
						colname += ", "+columnname;
					}
					if(values.length()>0) {
						Object value = field.get(object);
						if(field.getType().toString().equals("class java.lang.String")) {
							values += ","+"\'"+value+"\'";
						}
						else if(field.getType().toString().equals("int")) {
							values += ","+value;
						}
						else if(field.getType().toString().equals("boolean")) {
							values += ","+"\'"+value+"\'";
						}
						System.out.println("Value :"+value);
						
					}
					else {
						Object value = field.get(object);
						if(field.getType().toString().equals("class java.lang.String")) {
							values += "\'"+value+"\'";
						}
						else if(field.getType().toString().equals("int")) {
							values += value;
						}
						else if(field.getType().toString().equals("boolean")) {
							values +="\'"+value+"\'";
						}
						System.out.println("Value :"+value);
					}
				}
			}
			System.out.println("All values :"+values);
			String finalquery = "Insert into "+tablename+" ("+colname+") " + " values"+ "("+values+")";
			PreparedStatement pstmt = connection.prepareStatement(finalquery);
			int affectedrows = pstmt.executeUpdate();
			connection.close();
			return true;
		}
		else {
			return false;
		}
	}
	
	
	
	
	
	public List<T> getAll() throws SQLException, InstantiationException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException, SecurityException {
		if(clazz.isAnnotationPresent(Table.class)) {
			Table table = clazz.getAnnotation(Table.class);
			String tablename = table.name();
			String query = "Select * from "+tablename;
			Connection connection = MySqlDbUtil.getConnection();
			PreparedStatement pstmt = connection.prepareStatement(query);
			ResultSet rs = pstmt.executeQuery();
			List<T> objects = new ArrayList<>();
			ResultSetMetaData meta = rs.getMetaData();
			int columnCount = meta.getColumnCount();
			while(rs.next()) {
				T object = clazz.getDeclaredConstructor().newInstance();
				for(int i =1;i<=columnCount;i++) {
					String columnName = meta.getColumnName(i);
					Object value = rs.getObject(i);
					try {
	                    Field field = clazz.getDeclaredField(columnName);
	                    field.setAccessible(true);
	                    field.set(object, value);
	                } catch (NoSuchFieldException e) {
	                	
	                }	
					
				}
				objects.add(object);		
			}
			return objects;
			
		}
		return null;
	}
	
	
	public T getById(int id) throws SQLException, InstantiationException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException, SecurityException {
		if(clazz.isAnnotationPresent(Table.class)) {
			Connection connection = MySqlDbUtil.getConnection();
			Table table = clazz.getAnnotation(Table.class);
			String tablename = table.name();
			DatabaseMetaData metaData = connection.getMetaData();
			ResultSet res = metaData.getPrimaryKeys(null,null,tablename);
			String colName = "";
			while(res.next()) {
				colName = res.getString("COLUMN_NAME");
			}
			
			
			String query = "Select * from "+tablename+" where "+colName + "= ?";
			
			PreparedStatement pstmt = connection.prepareStatement(query);
			pstmt.setInt(1,id);
			ResultSet rs = pstmt.executeQuery();
			List<T> objects = new ArrayList<>();
			ResultSetMetaData meta = rs.getMetaData();
			int columnCount = meta.getColumnCount();
			while(rs.next()) {
				T object = clazz.getDeclaredConstructor().newInstance();
				for(int i =1;i<=columnCount;i++) {
					String columnName = meta.getColumnName(i);
					Object value = rs.getObject(i);
					try {
	                    Field field = clazz.getDeclaredField(columnName);
	                    field.setAccessible(true);
	                    field.set(object, value);
	                } catch (NoSuchFieldException e) {
	                	
	                }	
				}
				return object;
			}
		}
		return null;
	}
	
	
	public boolean deleteById(int id) throws SQLException, InstantiationException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException, SecurityException {
		if(clazz.isAnnotationPresent(Table.class)) {
			Connection connection = MySqlDbUtil.getConnection();
			Table table = clazz.getAnnotation(Table.class);
			String tablename = table.name();
			DatabaseMetaData metaData = connection.getMetaData();
			ResultSet res = metaData.getPrimaryKeys(null,null,tablename);
			String colName = "";
			while(res.next()) {
				colName = res.getString("COLUMN_NAME");
			}
			
			
			String query = "Delete from "+tablename+" where "+colName + "= ?";
			
			PreparedStatement pstmt = connection.prepareStatement(query);
			pstmt.setInt(1,id);
			int affectedRows = pstmt.executeUpdate();
			connection.close();
			return affectedRows>0;
	}
		else {
			return false;
		}
	}
	
	
	
	public boolean updateById(T object) throws SQLException, IllegalArgumentException, IllegalAccessException {
		if(clazz.isAnnotationPresent(Table.class)) {
			Connection connection = MySqlDbUtil.getConnection();
			Table table = clazz.getAnnotation(Table.class);
			String tablename = table.name();
			
			String values ="";
			Field[] fields = clazz.getDeclaredFields();
			DatabaseMetaData metaData = connection.getMetaData();
			ResultSet res = metaData.getPrimaryKeys(null,null,tablename);
			String pkcolName = "";
			while(res.next()) {
				pkcolName = res.getString("COLUMN_NAME");
			}
			int id = -1;
			
			for(Field field : fields) {
				field.setAccessible(true);
				if(field.isAnnotationPresent(Id.class)) {
					id = field.getInt(object);
				}
				else if(values.length()<1) {
					if(field.getType().toString().equals("class java.lang.String") || field.getType().toString().equals("boolean")) {
						values +=field.getName()+"="+"\'"+field.get(object)+"\'";
					}
					else {
						values +=field.getName()+"="+field.get(object);
					}
					
				}
				
				else {
					if(field.getType().toString().equals("class java.lang.String") || field.getType().toString().equals("boolean")) {
						values +=", "+field.getName()+"="+"\'"+field.get(object)+"\'";
					}
					else {
						values +=", "+field.getName()+"="+field.get(object);
					}
				}
			
 			}
			System.out.println(values);
			
			
			String query = "Update "+ tablename +" set "+values +" where "+pkcolName + "=?"; 
			PreparedStatement pstmt = connection.prepareStatement(query);
			pstmt.setInt(1, id);
			System.out.println(pstmt.toString());
			
			int affectedrows = pstmt.executeUpdate();
			connection.close();
			return affectedrows>0;
		}	
		else {
			return false;
		}	
		
	}
	
	
	
	public ResultSet executeQuery(String query, Class<?> claxx) throws SQLException {
		
		Connection connection = MySqlDbUtil.getConnection();
		PreparedStatement pstmt = connection.prepareStatement(query);
		
		
		return null;
	}
	
	
	
	
	
}
