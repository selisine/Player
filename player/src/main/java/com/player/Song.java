package com.player;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;


public class Song implements Serializable {
    public static enum Meta {
        NAME, //String
        COVER_IMAGE, //Image
        ARTIST, //String
        DONATION_URL, //String
        RAW_DURATION, //Long
        DURATION, //String
        PATH //File
    }
    enum Analytics {
        TIMES_PLAYED //Long
    }
    final public Map<Meta, Object> metadata = new HashMap<>();
    //Constructor
    public Song() throws FileNotFoundException {
        //Default values
        metadata.put(Meta.NAME, "");
        metadata.put(Meta.COVER_IMAGE, null);
        metadata.put(Meta.ARTIST, "");
        metadata.put(Meta.DONATION_URL, "");
        metadata.put(Meta.RAW_DURATION, 0);
        metadata.put(Meta.DURATION, "");
        metadata.put(Meta.PATH, null);
        //Ensure file exists
        File f = (File) get(Meta.PATH);
        if (!f.isFile()){
            throw new FileNotFoundException("Song file not found: \"" + f + "\"");
        }
    }
    //Getters
    //Functions the same as Map.get, but keeps the responsibilty to Song and avoids long method chaining
    public Object get(Meta k){
        return metadata.get(k);
    }
    //Setters
    //Calculates and updates the duration metadata
    public void calculateDuration() throws FileNotFoundException {
        File f = (File) metadata.get(Meta.PATH);

        try {
            // https://stackoverflow.com/questions/3009908/how-do-i-get-a-sound-files-total-time-in-java
            AudioInputStream ais = AudioSystem.getAudioInputStream(f);
            AudioFormat format = ais.getFormat();
            long frames = ais.getFrameLength();
            frames /= format.getFrameRate();
            metadata.replace(Meta.RAW_DURATION, frames);
            long h = frames / 3600;
            long m = (frames % 3600) / 60;
            long s = frames % 60; 
            String timestamp = String.format("%02d:%02d:%02d", h, m, s);
            metadata.replace(Meta.DURATION, timestamp);
        } catch (UnsupportedAudioFileException | IOException e){
            throw new FileNotFoundException("Song file not found: \"" + f + "\"");
        }   
    }
    //Functions the same as Map.replace, but keeps the responsibilty to Song and avoids long method chaining
    public void replace(Meta k, Object v){
        metadata.replace(k, v);
    }
}
