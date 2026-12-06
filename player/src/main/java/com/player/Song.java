package com.player;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.Serializable;

public class Song implements Serializable {
    String name;
    String artist;
    String artistURL;
    File path;
    int seconds;

    public Song(String name, String artist, String artistURL, String path, int seconds) throws FileNotFoundException {
        this.name = name;
        this.artist = artist;
        this.artistURL = artistURL;
        this.path = new File(path);
        this.seconds = seconds;

        if (!this.path.isFile()){
            throw new FileNotFoundException(String.format("%s song file not found.", name));
        }
    }
    //Getters
    public String getName(){
        return name;
    }
    public String getArtist(){
        return artist;
    }
    public String getArtistURL(){
        return artistURL;
    }
    public String getPath(){
        return path.getPath();
    }
    public int getSeconds(){
        return seconds;
    }
    public String getTimeStamp(){
        double seconds = this.seconds; 
        double minutes = Math.floor(seconds / 60);
        seconds %= 60;
        String secondsString = String.format((seconds < 10) ? "0%.0f" : "%.0f", seconds);
        String minutesString = String.format((minutes < 10 && minutes > 0) ? "0%.0f" : "%.0f", minutes);

        return String.format("%s:%s", minutesString, secondsString);
    }
    @Override 
    public String toString(){
        return String.format("\"%s\" by %s", name, artist);
    }
    //Setters
    public void setName(String name){
        this.name = name;
    }
    public void setArtist(String artist){
        this.artist = artist;
    }
    public void setDonationURL(String artistURL){
        this.artistURL = artistURL;
    }
    public void setPath(String path){
        this.path = new File(path);
    }
    public void setSeconds(int seconds){
        this.seconds = seconds;
    }
}
