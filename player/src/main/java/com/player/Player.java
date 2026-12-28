package com.player;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;

import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;

public final class Player {
    static ArrayList<Playlist> playlists = new ArrayList<Playlist>();
    static Playlist currentPlaylist;
    static File playlistsDir = new File("/home/selisine/Documents/Projects/player/playlists"); //TODO Assume directory exists for now. Create handler later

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
        currentPlaylist = playlists.get(index);
    }
    public static void addPlaylist() throws IOException {
        //TODO adjust path format based on OS
        File f = new File(String.format("%s/%s.bin", playlistsDir, "New Playlist"));
        
        f.createNewFile();
        playlists.add(new Playlist("New Playlist", f.getPath()));
    }
    //Overloaded for existing playlists
    public static void addPlaylist(Stage stage) throws IOException {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new ExtensionFilter("Playlist files", "*.bin"));
        File f = fc.showOpenDialog(stage);
        //TODO copy bin file to playlists folder?
        playlists.add(new Playlist(f.getName(), f.getPath()));
    }
    public static void deletePlaylist(Playlist p){
        playlists.remove(p);
        p.path.delete();
    }
}
