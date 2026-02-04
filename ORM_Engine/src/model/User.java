package model;

import com.ormTool.annotations.AutoIncrement;
import com.ormTool.annotations.Column;
import com.ormTool.annotations.Id;
import com.ormTool.annotations.Table;

@Table(name = "User")
public class User {
	@Id
	@AutoIncrement
	@Column(name = "userid")
	public int userid;
	@Column(name = "username")
	public String username;
	@Column(name = "password")
	private String password;

	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public User() {
		
	}
	public User(String username, String password) {
		this.username = username;
		this.password = password;
	}
	
	
	@Override
	public String toString() {
		return "User [userid=" + userid + ", username=" + username + ", password=" + password + "]"+"\n";
	}
	
	
}
