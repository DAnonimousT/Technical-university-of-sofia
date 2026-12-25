package servers;

import java.lang.classfile.instruction.DiscontinuedInstruction.RetInstruction;

public class DataBase{
  private int id;
  private String username;
  private int passwordCode;

  public DataBase(int id,String username,int passwordCode){
    this.id = id;
    this.username = username;
    this.passwordCode = passwordCode;
  }

  public String getUsername(){
    return username;
  }
  public int getPasswordCode(){
    return passwordCode;
  }
  public int getId(){
    return id;
  }
}
