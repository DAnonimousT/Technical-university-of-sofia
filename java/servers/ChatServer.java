package servers;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Scanner;


public class ChatServer {
  
  private static final int PORT = 6967;

  private static final Set<PrintWriter> clients = ConcurrentHashMap.newKeySet();

  public static void main(String[] args) throws IOException {
      try(ServerSocket server = new ServerSocket(PORT)){
        System.out.println("Server starts on port: " + PORT);

        ArrayList<DataBase> db = new ArrayList<>();
        insertUsers(db);
        


        while (true) {
          Socket socket = server.accept();
          System.out.println("New Client Connected!");

          Thread clientThread = new Thread(() -> handleClient(socket, db));
          clientThread.start();
        }

      }
  }
  private static void handleClient(Socket socket, ArrayList<DataBase> db) {
  
    PrintWriter output = null;

    try (
        Socket client = socket;

        BufferedReader input = new BufferedReader(
            new InputStreamReader(
                client.getInputStream(),
                StandardCharsets.UTF_8
            )
        );

        PrintWriter writer = new PrintWriter(
            new OutputStreamWriter(
                client.getOutputStream(),
                StandardCharsets.UTF_8
            ),
            true
        )
    ) {

        output = writer;
        clients.add(output);
        broadcast("Enter your username: ");
        String username = input.readLine();
        broadcast("Enter your password: ");
        String password = input.readLine();
        int passwordCode = password.hashCode(); 

        boolean isAuth = authentication(username, passwordCode, db);

        if(isAuth)
          System.out.println("Its Auth");
        else{ 
          System.out.println("Its not Auth");  
      }
        broadcast("A new client joined the chat!");
        
        String message;

        while ((message = input.readLine()) != null){
            System.out.println(username + ": " + message);
            broadcast(username + ": " + message);
        }

    } catch (IOException e) {

        System.out.println("Client connection error: " + e.getMessage());

    } finally {

        if (output != null) {
            clients.remove(output);
            broadcast("A client left the chat.");
        }

        System.out.println("Client disconnected.");
    }
  }
  private static void broadcast(String message) {
    for (PrintWriter client : clients) {
      client.println(message);
    }
  }

  private static void insertUsers(ArrayList<DataBase> db){
    
    Scanner scanner = new Scanner(System.in);
    for(int i = 1; i <= 2; i++){
      System.out.println("Enter usrname: ");
      String setUsername = scanner.nextLine();
      System.out.println("Enter password: ");
      int setPasswordCode = scanner.nextLine().hashCode();
      db.add(new DataBase(i, setUsername, setPasswordCode));
      System.out.println("User added");
    }
  }
  private static boolean authentication(String username, int passwordCode, ArrayList<DataBase> db)
  {
    String name = username;
    int password = passwordCode;
    for(DataBase user : db){
      System.out.println(user.getUsername() + " " + user.getPasswordCode());
    }
    System.out.println(name + " " + password);
    for(DataBase user : db){
        if(Objects.equals(user.getUsername(), username)){
          if(passwordCode == user.getPasswordCode()){
            System.out.println("User is auth");
            return true;
          }
        }
    }
    return false;
  }
}
