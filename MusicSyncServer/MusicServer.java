import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class MusicServer {

    // Global Queue stores "Title;VideoID"
    private static final Queue<String> songQueue = new LinkedList<>();
    private static Process currentProcess = null;
    
    // CACHE SYSTEM
    private static final String CACHE_DIR = "/tmp/musicsync_cache/";

    public static void main(String[] args) {
        int port = 5000;
        System.out.println("Server starting on port " + port + "...");

        // Ensure cache dir exists
        new File(CACHE_DIR).mkdirs();

        // 1. START THE AUDIO ENGINE
        new Thread(MusicServer::playbackLoop).start();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Waiting for connection...");
            Socket clientSocket = serverSocket.accept();
            System.out.println("Client connected: " + clientSocket.getInetAddress());

            BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true);

            String message;
            while ((message = reader.readLine()) != null) {
                System.out.println("Command: " + message);

                if (message.startsWith("SEARCH:")) {
                    String query = message.substring(7);
                    System.out.println(">> Searching: " + query);
                    writer.println("RESULTS:" + searchYouTube(query));
                }
                
                else if (message.startsWith("PLAY_URL:")) {
                    String id = message.substring(9);
                    synchronized (songQueue) {
                        songQueue.clear(); 
                        songQueue.add("Unknown Title;" + id); 
                    }
                    stopCurrent(); 
                }

                else if (message.startsWith("QUEUE:")) {
                    String payload = message.substring(6);
                    synchronized (songQueue) {
                        songQueue.add(payload);
                    }
                    System.out.println(">> Added to queue. Size: " + songQueue.size());
                    
                    // Trigger preloader immediately if we are playing but nothing is cached
                    triggerPreload(); 
                }

                else if (message.equals("GET_QUEUE")) {
                    StringBuilder sb = new StringBuilder("QUEUE_LIST:");
                    synchronized (songQueue) {
                        if (songQueue.isEmpty()) sb.append("EMPTY");
                        else sb.append(String.join("|", songQueue));
                    }
                    writer.println(sb.toString());
                }

                else if (message.equals("NEXT")) {
                    stopCurrent(); 
                } 
                else if (message.equals("PREV")) stopCurrent();
                else if (message.equals("PLAY_PAUSE")) {
                    if (currentProcess != null && currentProcess.isAlive()) {
                        runCommand("playerctl play-pause");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- THE SMART ENGINE ---
    public static void playbackLoop() {
        while (true) {
            try {
                if (currentProcess == null || !currentProcess.isAlive()) {
                    String nextData = null;
                    synchronized (songQueue) {
                        nextData = songQueue.poll();
                    }

                    if (nextData != null) {
                        String[] parts = nextData.split(";");
                        String videoId = (parts.length > 1) ? parts[1] : parts[0];
                        String title = parts[0];

                        System.out.println(">> LOOP: Playing -> " + title);
                        
                        // 1. Check if we preloaded it
                        File cachedFile = new File(CACHE_DIR + videoId + ".webm");
                        String source;
                        
                        if (cachedFile.exists()) {
                            System.out.println(">> CACHE HIT: Playing from local disk!");
                            source = cachedFile.getAbsolutePath();
                        } else {
                            System.out.println(">> CACHE MISS: Streaming from Web...");
                            source = "https://www.youtube.com/watch?v=" + videoId;
                        }

                        // 2. Play
                        ProcessBuilder pb = new ProcessBuilder("/usr/bin/mpv", "--no-video", source);
                        currentProcess = pb.start();
                        
                        // 3. WHILE PLAYING -> PRELOAD THE *NEXT* SONG
                        triggerPreload();

                        // 4. Wait for finish
                        currentProcess.waitFor();
                        
                        // 5. Cleanup played file to save space
                        if (cachedFile.exists()) cachedFile.delete();
                        
                    } else {
                        Thread.sleep(1000);
                    }
                } else {
                    Thread.sleep(500);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Looks at the queue and downloads the NEXT song in the background
    public static void triggerPreload() {
        new Thread(() -> {
            String nextUp = null;
            synchronized (songQueue) {
                nextUp = songQueue.peek(); // Just look, don't remove
            }
            
            if (nextUp != null) {
                String[] parts = nextUp.split(";");
                String videoId = (parts.length > 1) ? parts[1] : parts[0];
                File target = new File(CACHE_DIR + videoId + ".webm");

                if (!target.exists()) {
                    System.out.println(">> PRELOADER: Downloading next song (" + videoId + ")...");
                    try {
                        // yt-dlp download command (Audio Only)
                        new ProcessBuilder(
                            "yt-dlp", 
                            "-f", "bestaudio", 
                            "-o", target.getAbsolutePath(), 
                            "https://www.youtube.com/watch?v=" + videoId
                        ).start().waitFor();
                        System.out.println(">> PRELOADER: Download Complete!");
                    } catch (Exception e) {
                        System.out.println(">> PRELOADER FAILED: " + e.getMessage());
                    }
                }
            }
        }).start();
    }

    public static void stopCurrent() {
        if (currentProcess != null && currentProcess.isAlive()) {
            currentProcess.destroy(); 
        }
    }

    public static void runCommand(String command) {
        try {
            new ProcessBuilder("bash", "-c", command + " &").start();
        } catch (IOException e) {
            System.out.println("Cmd Failed: " + command);
        }
    }

    public static String searchYouTube(String query) {
        try {
            String[] command = { "yt-dlp", "ytsearch3:" + query, "--print", "%(title)s;%(id)s;%(thumbnail)s", "--no-playlist" };
            Process process = new ProcessBuilder(command).start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            List<String> items = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) items.add(line);
            return String.join("|", items);
        } catch (Exception e) { return "Error"; }
    }
}