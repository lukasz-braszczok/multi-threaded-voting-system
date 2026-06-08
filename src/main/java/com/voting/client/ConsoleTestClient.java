package com.voting.client;

import com.voting.model.Message;
import com.voting.model.Type;
import com.voting.model.Poll;
import com.voting.model.User;
import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.Scanner;

/**
 * Detached test client environment executing strictly within the standard system console loop.
 * Bypasses graphic system overheads to isolate, analyze, diagnose and test socket networks.
 */
public class ConsoleTestClient {

    /**
     * Executes localized system routines connecting to port 12345.
     * @param args Runtime startup arguments.
     */
    public static void main(String[] args) {
        try (Socket s = new Socket("localhost", 12345);
             ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(s.getInputStream());
             Scanner scanner = new Scanner(System.in)) {

            System.out.println(">>> Connection to polling network established successfully. <<<");

            // Loop running until authorization credentials pass
            while (true) {
                System.out.print("Enter login credential: ");
                String login = scanner.nextLine();
                System.out.print("Enter matching password: ");
                String password = scanner.nextLine();

                out.writeObject(new Message(Type.LOGIN, new String[]{login, password}));
                Message resp = (Message) in.readObject();

                if (resp.getType() == Type.LOGIN_SUCCESS) {
                    System.out.println("Access Granted! User: " + ((User)resp.getData()).getLogin());
                    break;
                }
                System.out.println("Access Denied. Check credentials.");
            }

            // Fetch dynamic system state information
            System.out.println("\nQuerying remote data indices...");
            out.writeObject(new Message(Type.GET_POLLS, null));
            @SuppressWarnings("unchecked")
            List<Poll> polls = (List<Poll>) ((Message) in.readObject()).getData();

            for (Poll p : polls) {
                System.out.println("\nID: " + p.getId() + " | Question: " + p.getQuestion());
                System.out.println("Dynamic Answer Paths: " + p.getOptions());
            }

            // Testing write validation bounds
            System.out.print("\nSubmit vote (Structure -> ID:Choice text): ");
            String choice = scanner.nextLine();
            out.writeObject(new Message(Type.VOTE, choice));

            Message result = (Message) in.readObject();
            if (result.getType() == Type.VOTE_SUCCESS) {
                System.out.println("Transaction finalized: Vote registered!");
            } else {
                System.out.println("Transaction rejected: Constraint block caught duplicate voting.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}