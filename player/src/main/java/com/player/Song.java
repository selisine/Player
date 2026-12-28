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
    Map<SongMetadata, String> metadata; 

    public Song(Map<SongMetadata, String> metadata) throws FileNotFoundException {
        try {
            this.metadata = metadata;
            
            File f = new File(this.metadata.get(SongMetadata.PATH));
            
            if (!f.isFile()){
                throw new FileNotFoundException("Song file not found: \"" + f + "\"");
            }   
        } catch (NullPointerException npe){
            this.metadata = new HashMap<>();
            this.metadata.put(SongMetadata.NAME, "");
            this.metadata.put(SongMetadata.ARTIST, "");
            this.metadata.put(SongMetadata.DONATION_URL, "");
            this.metadata.put(SongMetadata.RAW_DURATION, "0");
            this.metadata.put(SongMetadata.DURATION, "00:00");
            this.metadata.put(SongMetadata.PATH, "");
        }

    }
    //Getters
    public Map<SongMetadata, String> getMetadata(){
        return metadata;
    }
    //Helpers
    public static long getRawDuration(File f) throws UnsupportedAudioFileException, IOException{
        /*
            File duration vars
            https://stackoverflow.com/questions/3009908/how-do-i-get-a-sound-files-total-time-in-java
        */
        AudioInputStream ais = AudioSystem.getAudioInputStream(f);
        AudioFormat format = ais.getFormat();
        long frames = ais.getFrameLength();
        frames /= format.getFrameRate();
        
        return frames;
    }
    public static String getDuration(File f) throws UnsupportedAudioFileException, IOException{
        long frames = getRawDuration(f);

        long h = frames / 3600;
        long m = (frames % 3600) / 60;
        long s = frames % 60; 
        String timestamp = String.format("%02d:%02d:%02d", h, m, s);

        return timestamp;
    }
}
