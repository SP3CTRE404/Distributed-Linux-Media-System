package com.example.musicsyncclient;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.io.PrintWriter;
public class MusicClient {
    private final ExecutorService executor = Executors.newCachedThreadPool(); // Allow multiple threads so listening doesn't block sending
    private Socket socket;
    private MessageListener listener;
    public void setListener(MessageListener listener){
        this.listener = listener;
    }
    public void connect(String ip, int port) {

        executor.execute(()-> {
            try {
                this.socket = new Socket(ip, port);
                android.util.Log.d("MusicClient", "Connected to " + ip);

                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                String message;

                while((message = reader.readLine()) != null){
                   listener.onMessageReceived(message);
                }
            } catch (IOException e) {
                android.util.Log.e("MusicClient", "Connected failed!" + e);
            }
        });
    }
    public void sendCommand(String command){
        executor.execute(()-> {
            try{
                if(socket != null && socket.isConnected()){
                    PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
                    writer.println(command);
                    android.util.Log.d("MusicClient", "Command sent: " + command);
                }
            } catch (IOException e){
                android.util.Log.e("MusicClient", "Error sending command", e);
                }
        });
    }
}