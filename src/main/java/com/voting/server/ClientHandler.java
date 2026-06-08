package com.voting.server;

import com.voting.model.Message;
import com.voting.model.Type;
import com.voting.model.Poll;
import com.voting.model.User;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import java.util.Map;

/**
 * Dedicated runnable execution task responsible for hosting, managing,
 * and responding to an individual connected client session via I/O streams.
 */
public class ClientHandler implements Runnable {
    private Socket socket;
    private DatabaseManager db;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    /**
     * Constructs a handler matching a newly acquired client socket connection.
     * @param s The raw TCP link returned by the server listener.
     */
    public ClientHandler(Socket s) {
        this.socket = s;
        this.db = new DatabaseManager(); // Spawns isolated lifecycle database context
    }

    /**
     * Dedicated thread execution loop processing independent application stream data.
     */
    @Override
    public void run() {
        try {
            // Establishing serial object streams over the wire
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            // Continuous listening loop processing native payload envelopes
            while (true) {
                Message msg = (Message) in.readObject();
                if (msg == null) break;

                switch (msg.getType()) {
                    case LOGIN:
                        String[] loginCredentials = (String[]) msg.getData();
                        User u = db.login(loginCredentials[0], loginCredentials[1]);
                        out.writeObject(new Message(u != null ? Type.LOGIN_SUCCESS : Type.LOGIN_ERROR, u));
                        break;

                    case REGISTER:
                        String[] regCredentials = (String[]) msg.getData();
                        boolean isRegistered = db.register(regCredentials[0], regCredentials[1]);
                        out.writeObject(new Message(isRegistered ? Type.REGISTER_SUCCESS : Type.REGISTER_ERROR, null));
                        break;

                    case GET_POLLS:
                        List<Poll> polls = db.getPolls();
                        out.writeObject(new Message(Type.SEND_POLLS, polls));
                        break;

                    case VOTE:
                        String rawVote = (String) msg.getData();
                        String[] voteParts = rawVote.split(":");
                        int pollId = Integer.parseInt(voteParts[0]);
                        String option = voteParts[1];

                        // Safety fallback placeholder id context mapped from system session bounds
                        boolean voteCast = db.castVote(1, pollId, option);
                        out.writeObject(new Message(voteCast ? Type.VOTE_SUCCESS : Type.VOTE_ERROR, null));
                        break;

                    case GET_RESULTS:
                        int resultsPollId = (Integer) msg.getData();
                        Map<String, Integer> results = db.getResults(resultsPollId);
                        out.writeObject(new Message(Type.SEND_RESULTS, results));
                        break;

                    case ADD_POLL:
                        Object[] pollData = (Object[]) msg.getData();
                        String question = (String) pollData[0];
                        @SuppressWarnings("unchecked")
                        List<String> options = (List<String>) pollData[1];
                        boolean isPollAdded = db.addPoll(question, options);
                        out.writeObject(new Message(isPollAdded ? Type.ADMIN_SUCCESS : Type.ADMIN_ERROR, null));
                        break;

                    case DELETE_POLL:
                        int idToDelete = (Integer) msg.getData();
                        boolean isDeleted = db.deletePoll(idToDelete);
                        out.writeObject(new Message(isDeleted ? Type.ADMIN_SUCCESS : Type.ADMIN_ERROR, null));
                        break;

                    case EDIT_POLL:
                        Object[] editData = (Object[]) msg.getData();
                        int idToEdit = (Integer) editData[0];
                        String newQuestion = (String) editData[1];
                        boolean isEdited = db.editPoll(idToEdit, newQuestion);
                        out.writeObject(new Message(isEdited ? Type.ADMIN_SUCCESS : Type.ADMIN_ERROR, null));
                        break;

                    case EDIT_OPTION:
                        Object[] optionData = (Object[]) msg.getData();
                        int oPollId = (Integer) optionData[0];
                        String oldText = (String) optionData[1];
                        String newText = (String) optionData[2];
                        boolean isOptionEdited = db.editOption(oPollId, oldText, newText);
                        out.writeObject(new Message(isOptionEdited ? Type.ADMIN_SUCCESS : Type.ADMIN_ERROR, null));
                        break;
                }
            }
        } catch (Exception e) {
            System.out.println("Client structural connection lifecycle ended gracefully.");
        } finally {
            // Guarantee resource isolation and disposal upon active socket severing
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}