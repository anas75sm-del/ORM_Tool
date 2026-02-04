package main;
import java.lang.reflect.InvocationTargetException;
import java.sql.SQLException;

import com.ormTool.templates.*;
import model.User;

public class Main {
	public static void main(String[] args) {
		OrmTemplate<User> orm = null;
		try {
			orm = new OrmTemplate<>(User.class);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		try {
			System.out.println(orm.CreateTable());
			User user = new User("L","12345678");
			System.out.println(orm.save(user));
			System.out.println(orm.getAll().toString());		
			System.out.println(orm.updateById(user));
			
		} catch (SQLException | IllegalArgumentException | IllegalAccessException | SecurityException | InstantiationException | InvocationTargetException | NoSuchMethodException e) {
			e.printStackTrace();
		}
	}
}