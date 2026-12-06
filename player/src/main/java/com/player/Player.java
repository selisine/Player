package com.player;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;

public final class Player {
    static ArrayList<Playlist> playlists = new ArrayList<Playlist>();
    static Playlist currentPlaylist;
    static File playlistsDir = new File("C:\\Users\\aiden\\Docs\\playlists"); //TODO Assume directory exists for now. Create handler later

    public static void loadPlaylists() throws FileNotFoundException, IOException {
        for (File f : playlistsDir.listFiles()){
            //Strip .bin
            String name = f.getName().substring(0, f.getName().length() - ".bin".length());
            playlists.add(new Playlist(name, f.getPath()));
        }
    }
    //Getters
    public static ArrayList<Playlist> getPlaylists(){
        return playlists;
    }
    public static Playlist getCurrentPlaylist(){
        return currentPlaylist;
    }
    //Setters
    public static void setCurrentPlaylist(int index){
        Player.currentPlaylist = playlists.get(index);
    }
    public static void addPlaylist(String name) throws IOException {
        File f = new File(String.format("%s\\%s.bin", playlistsDir, name));
        
        f.createNewFile();
        playlists.add(new Playlist(name, f.getPath()));
    }
    public static void deletePlaylist(Playlist p){
        playlists.remove(p);
        p.path.delete();
    }
}
