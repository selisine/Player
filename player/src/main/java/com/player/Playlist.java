package com.player;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class Playlist implements Serializable {
    public static enum Meta {
        NAME, //String
        COVER_IMAGE, //Image
        RAW_DURATION, //Long
        DURATION, //String
        PATH //File
    }
    Map<Meta, Object> metadata;
    ArrayList<Song> songs;
    //Constructor
    Playlist(){
        //Default values
        metadata = new HashMap<>();
        metadata.put(Meta.NAME, "");
        metadata.put(Meta.COVER_IMAGE, null);
        metadata.put(Meta.RAW_DURATION, 0);
        metadata.put(Meta.DURATION, "");
        metadata.put(Meta.PATH, null);
    }
    //Getters
    //Functions the same as Map.get, but keeps the responsibilty to Song and avoids long method chaining
    public Object get(Meta k){
        return metadata.get(k);
    }
    public ArrayList<Song> getSongs(){
        return songs;
    }
    public Song getSong(int index){
        return songs.get(index);
    }
    //Setters
    //Calculates and updates the duration metadata
    public void calculateDuration() throws FileNotFoundException {
        //Raw Duration
        songs.forEach(e -> {
            long rawDuration = (Long) metadata.get(Meta.RAW_DURATION) + (Long) e.get(Song.Meta.RAW_DURATION);
            metadata.replace(Meta.RAW_DURATION, rawDuration);
        });
        //Duration
        long frames = (Long) metadata.get(Meta.RAW_DURATION);
        long h = frames / 3600;
        long m = (frames % 3600) / 60;
        long s = frames % 60; 
        String timestamp = String.format("%02d:%02d:%02d", h, m, s);
        metadata.replace(Meta.DURATION, timestamp);
    }
    //Functions the same as Map.replace, but keeps the responsibilty to Song and avoids long method chaining
    public void replace(Meta k, Object v){
        metadata.replace(k, v);
    }
    //File stuff
    void loadSongs() throws IOException {
        try {        
            //Clear so we don't have song dupes 
            songs.clear();
            //Open file and read to EOF
                //File will always be found as this gets checked
            FileInputStream fis = new FileInputStream((File) metadata.get(Meta.PATH));
            ObjectInputStream ois = new ObjectInputStream(fis);
            while (fis.read() != -1){ //TODO this might mess up the file cursor
                songs.add(((Song) ois.readObject()));
            }
            //Close at EOF
            ois.close();
            fis.close();         
        } catch (FileNotFoundException | ClassNotFoundException ignore){}
        catch (IOException e){
            throw new IOException("File is corrupted.");
        }

    }
    void saveSongs() throws IOException {
        try {
            FileOutputStream fos = new FileOutputStream((File) metadata.get(Meta.PATH));
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(this);
            for (Song s : songs){
                oos.writeObject(s); //This should overwrite by default
            } 
            fos.close();
            oos.close();
        } catch (FileNotFoundException ignore){}
    }
    // void compressPlaylist() throws FileNotFoundException, IOException {
    //     // Create a duplicate Playlist of the currentPlaylist
    //     Playlist exported = this;
    //     // Create a directory named {playlistName}_export
    //     File f = new File("../%s");

    //     f.mkdir();

    //     // Change all paths for each Song object in the duplicate
    //     for (Song s : exported.getSongs()){
    //         s.getMetadata().replace(Song.Meta.PATH, f.getPath());
    //     }

    //     // TODO In the directory, create and write Songs to a bin file named {playlistName}

    //     // TODO Copy the original song files (pre-path change) to the directory 
        
    //     // https://www.digitalocean.com/community/tutorials/java-copy-file
    // }
    Song importSong(File f) {
        Song s = new Song();
        try {
            s.replace(Song.Meta.NAME, f.getName());
            s.replace(Song.Meta.PATH, f.getPath());
            //Path is assured to exist as user clicks on a file 
            s.calculateDuration();
            songs.add(s);
        } catch (FileNotFoundException ignore){} 
        return s;
    }
}
