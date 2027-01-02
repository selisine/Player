package com.player;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.ArrayList;

import javax.sound.sampled.UnsupportedAudioFileException;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;

/**
	@author Ellie Pike, selisine@duck.com
*/ 
public class Controller {
    @FXML
    VBox songTxtAreaVBox;
    @FXML
    TextArea songNameTxtArea;
    @FXML
    TextArea songArtistTxtArea;
    @FXML
    TextArea donationURLTxtArea;
    @FXML 
    TextArea songPathTxtArea;
    @FXML
    Label songTimeLbl;
    @FXML
    TextArea playlistNameTxtBox;
    @FXML
    Label playlistTotalMinsLbl;
    @FXML 
    Label playlistSongCntLbl; 
    @FXML
    Menu fileMnu;
    @FXML
    Menu selectPlaylistMnu = new Menu();
    @FXML 
    Menu createPlaylistMnu = new Menu();
    @FXML 
	ListView<Song> songLV = new ListView<Song>();
    Alert confirmDeleteAlert = new Alert(AlertType.CONFIRMATION, "Are you sure?");
    Alert noPlaylistSelectedAlert = new Alert(AlertType.ERROR, "No playlist selected!");  
	Alert noSongSelectedAlert = new Alert(AlertType.ERROR, "No song selected!");
    Alert fileNotFoundAlert = new Alert(AlertType.ERROR);
    String fileNotFoundString;
    ArrayList<Playlist> playlists;
    Playlist currentPlaylist;

	@FXML
	public void initalize() throws FileNotFoundException, IOException {
        
    }
    // https://stackoverflow.com/a/193987
    public static File getSettingsDirectory() {
        String userDocs = System.getProperty("user.home");
        if(userDocs == null) {
            throw new IllegalStateException("user.home==null");
        }
        File home = new File(userDocs);
        File settingsDirectory = new File(home, ".myappdir");
        if(!settingsDirectory.exists()) {
            if(!settingsDirectory.mkdir()) {
                throw new IllegalStateException(settingsDirectory.toString());
            }
        }
        return settingsDirectory;
    }
    //TODO settings page. This will be default location for now
    public static File getPlaylistDirectory() {
        String userDocs = System.getProperty("user.documents");
        if(userDocs == null) {
            throw new IllegalStateException("user.home==null");
        }
        File home = new File(userDocs);
        File playlistDirectory = new File(home, "myappdir");
        if(!playlistDirectory.exists()) {
            if(!playlistDirectory.mkdir()) {
                throw new IllegalStateException(playlistDirectory.toString());
            }
        }
        return playlistDirectory;
    }
    void updatePlaylistArray(){
        for (File f : getPlaylistDirectory().listFiles()){
            //Ensure file exists
            if (f.isFile()){
                Playlist p = new Playlist();
                playlists.add(p);   
            }
        }
    }
    //Populate playlist options in menu dropdown
    @FXML
    public void onFileMnuOpen() {
        //Clear existing items
        selectPlaylistMnu.getItems().clear();
        //Repopulate menu
        playlists.forEach(p -> {
            MenuItem m = new MenuItem((String) p.get(Playlist.Meta.NAME));
            m.setOnAction(e -> {
                updatePlaylistControls(selectPlaylistMnu.getItems().indexOf(m));
            });
            selectPlaylistMnu.getItems().add(m);
        });
    }
    void updatePlaylistControls(int index) {
        currentPlaylist = playlists.get(index);
        playlistNameTxtBox.setText((String) currentPlaylist.get(Playlist.Meta.NAME));
        playlistTotalMinsLbl.setText((String) currentPlaylist.get(Playlist.Meta.DURATION));
        playlistSongCntLbl.setText(String.valueOf(currentPlaylist.getSongs().size()));
        updateSongLV();
        songLV.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> onSongSelect());
    }
    @FXML
    public void savePlaylist() throws IOException {       
        currentPlaylist.replace(Playlist.Meta.NAME, playlistNameTxtBox.getText());
        currentPlaylist.calculateDuration();
        currentPlaylist.saveSongs(); 
    }
    @FXML
    public void addSong() {
        if (currentPlaylist != null){
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new ExtensionFilter("Audio Files", "*.wav", "*.mp3", "*.ogg"));
            File f = fc.showOpenDialog(App.getStage());

            updateSongControls(currentPlaylist.importSong(f));
            updateSongLV();
        } 
        else {
            noPlaylistSelectedAlert.show();
        }
    }
    void updateSongControls(Song s){
        songNameTxtArea.setText((String) s.get(Song.Meta.NAME));
        songArtistTxtArea.setText((String) s.get(Song.Meta.ARTIST));
        donationURLTxtArea.setText((String) s.get(Song.Meta.DONATION_URL));
        songTimeLbl.setText((String) s.get(Song.Meta.DURATION));
        songPathTxtArea.setText(((File) s.get(Song.Meta.PATH)).getPath());
    }
    @FXML
    public void deleteSong() {
        int index = getSelectedSongIndex();

        if (index != -1){
            currentPlaylist.getSongs().remove(index);
            updateSongLV();
            
            for (Node n : songTxtAreaVBox.getChildren()){
                ((TextArea) n).clear();
            }
        }
        else {
            noSongSelectedAlert.show();
        }
    }
    @FXML
    public void onSongSelect() {
        if (!currentPlaylist.getSongs().isEmpty()){
            updateSongControls(currentPlaylist.getSong(getSelectedSongIndex()));
        }
    }
    @FXML 
    public void saveSong() throws UnsupportedAudioFileException, IOException {
        int index = getSelectedSongIndex();
        if (index != -1){
            Song s = currentPlaylist.getSong(index);
            s.replace(Song.Meta.NAME, songNameTxtArea.getText());
            s.replace(Song.Meta.ARTIST, songArtistTxtArea.getText());
            s.replace(Song.Meta.DONATION_URL, donationURLTxtArea.getText());
            s.replace(Song.Meta.PATH, new File(songPathTxtArea.getText()));
            s.calculateDuration();
        }
        else {
            noSongSelectedAlert.show();
        }
    }
    @FXML 
    public void deletePlaylist() {
        if (currentPlaylist == null){
            noPlaylistSelectedAlert.show();
            return;
        }
        confirmDeleteAlert.showAndWait().ifPresent(response -> {
            if (response.equals(ButtonType.OK)) {
                playlists.remove(currentPlaylist);
                ((File) currentPlaylist.get(Playlist.Meta.PATH)).delete();
                //TODO clear playlist controls function like clear song controls
                playlistNameTxtBox.clear();
                playlistSongCntLbl.setText("Song Count: 0");
                playlistTotalMinsLbl.setText("Total Minutes: 0");
                songLV.getItems().clear();
            }
        });
    }
    @FXML 
    public void createPlaylist() throws IOException {
        //Handle duplicate file names
        File f = new File(String.format("%s/%s.bin", getPlaylistDirectory(), "New Playlist"));
        int duplicateCounter = 0;
        while (!f.createNewFile()) { 
            duplicateCounter++;
            f = new File(String.format("%s/%s.bin", getPlaylistDirectory(), String.format("New Playlist (%d)", duplicateCounter)));
        }
        //Update new playlist metadata
        currentPlaylist = new Playlist();
        currentPlaylist.replace(Playlist.Meta.NAME, f.getName());
        currentPlaylist.replace(Playlist.Meta.PATH, f);
        updatePlaylistControls(playlists.size() - 1);
    }
    @FXML 
    public void importPlaylist() throws IOException {
        //Open dialog
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new ExtensionFilter("Playlist files", "*.bin"));
        File f = fc.showOpenDialog(App.getStage());
        //Update new playlist metadata
        try {
            //Read Playlist object
            FileInputStream fis = new FileInputStream(f.getPath());
            ObjectInputStream ois = new ObjectInputStream(fis);
            currentPlaylist = (Playlist) ois.readObject();
            fis.close();
            ois.close();
            
            playlists.add(currentPlaylist);
            updatePlaylistControls(playlists.size() - 1);
        } catch (ClassNotFoundException ignore){}
    }
    public Controller(){
        try {
            initalize();
        } catch (Exception e){
            e.printStackTrace();
        }
    }
    public void updateSongLV(){
        currentPlaylist.getSongs().forEach(s -> {
            //Ensure file exists
            File f = (File) s.get(Song.Meta.PATH);
            fileNotFoundString = "The following song files could not be found and were not loaded:";
            if (!f.isFile()){
                fileNotFoundString += "\n\t" + f;
            } else {
                songLV.getItems().add(s);
            }
            fileNotFoundAlert.setContentText(fileNotFoundString);
            fileNotFoundAlert.show();
        });
        
    }
    public int getSelectedSongIndex(){
        return songLV.getSelectionModel().getSelectedIndex();
    }
}
