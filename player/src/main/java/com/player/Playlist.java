package com.player;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.sound.sampled.UnsupportedAudioFileException;


public class Playlist {
    //TODO playlist metadata enum & map
    String name;
    File path;
    long totalSeconds;
    ArrayList<Song> songs;

    Playlist(String name, String path) throws FileNotFoundException, IOException {
        this.name = name;
        this.path = new File(path);
        this.songs = new ArrayList<Song>();

        if (!this.path.isFile()){
            throw new FileNotFoundException("Playlist file not found: \"" + path + "\"");
        }
        if (this.path.length() > 0){
            loadSongs();
        }
    }
    void loadSongs() throws FileNotFoundException, IOException {
        FileInputStream fis = new FileInputStream(path);
        ObjectInputStream ois = new ObjectInputStream(fis);
        
        songs.clear(); //Clear so we don't have song dupes 

        try {        
            while (true){
                songs.add(((Song) ois.readObject()));
            }
        } catch (Exception e){
            //No songs in file found
            ois.close();
            fis.close();         
        }
    }
    void saveSongs() throws FileNotFoundException, IOException {
        FileOutputStream fos = new FileOutputStream(path);
        ObjectOutputStream oos = new ObjectOutputStream(fos);

        for (Song s : songs){
            oos.writeObject(s); //This should overwrite by default
        }

        fos.close();
        oos.close();
    }
    
    void compressPlaylist() throws FileNotFoundException, IOException {
        // Create a duplicate Playlist of the currentPlaylist
        Playlist exported = this;
        // Create a directory named {playlistName}_export
        File f = new File("../%s");

        f.mkdir();

        // Change all paths for each Song object in the duplicate
        for (Song s : exported.getSongs()){
            s.getMetadata().replace(SongMetadata.PATH, f.getPath());
        }

        // TODO In the directory, create and write Songs to a bin file named {playlistName}

        // TODO Copy the original song files (pre-path change) to the directory 
        
        // https://www.digitalocean.com/community/tutorials/java-copy-file
    }
    //Getters
    public String getName(){
        return name;
    }
    public File getPath(){
        return path;
    }
    public long getTotalSeconds(){
        totalSeconds = 0;

        for (Song s : songs){
            long seconds = Long.valueOf(s.getMetadata().get(SongMetadata.RAW_DURATION));
            totalSeconds += seconds;
        }

        return totalSeconds;
    }
    public String getTotalTimeStamp(){
        double seconds = getTotalSeconds();
        double minutes = Math.floor(seconds / 60);
        seconds %= 60;
        String secondsString = String.format((seconds < 10) ? "0%.0f" : "%.0f", seconds);
        String minutesString = String.format((minutes < 10 && minutes > 0) ? "0%.0f" : "%.0f", minutes);

        return String.format("%s:%s", minutesString, secondsString);
    }
    public ArrayList<Song> getSongs(){
        return songs;
    }
    public Song getSong(int index){
        return songs.get(index);
    }
    @Override 
    public String toString(){
        String output = String.format("# %s\n%s\n", name, getTotalTimeStamp());

        for (Song s : songs){
            output += s + "\n";
        }

        return output;
    }
    //Setters
    void setName(String name){
        this.name = name;
    }
    void setPath(String path){
        this.path = new File(path);
    }
    Song importSong(File f) throws FileNotFoundException, IOException, UnsupportedAudioFileException {
        Map<SongMetadata, String> data = new HashMap<SongMetadata,String>();

        data.put(SongMetadata.NAME, f.getName());
        data.put(SongMetadata.ARTIST, "");
        data.put(SongMetadata.DONATION_URL, "");
        data.put(SongMetadata.RAW_DURATION, String.valueOf(Song.getRawDuration(f)));
        data.put(SongMetadata.DURATION, Song.getDuration(f));
        data.put(SongMetadata.PATH, f.getPath());

        Song s = new Song(data);
        
        songs.add(s);
        return s;
    }
}
