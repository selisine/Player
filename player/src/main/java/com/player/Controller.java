package com.player;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Map;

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
    //Alerts
    Alert confirmDeleteAlert = new Alert(AlertType.CONFIRMATION, "Are you sure?");
    Alert noPlaylistSelectedAlert = new Alert(AlertType.ERROR, "No playlist selected!");  
	Alert noSongSelectedAlert = new Alert(AlertType.ERROR, "No song selected!");
    Alert fileNotFoundAlert = new Alert(AlertType.ERROR, "File not found!");

	@FXML
	public void initalize() throws FileNotFoundException, IOException {
        Player.loadPlaylists();
    }
    //Populate playlist options in menu dropdown
    @FXML
    public void onFileMnuOpen() {
        selectPlaylistMnu.getItems().clear();
        
        for (Playlist p : Player.getPlaylists()){
            MenuItem m = new MenuItem(p.getName());
            
            m.setOnAction(e -> {
                loadPlaylist(selectPlaylistMnu.getItems().indexOf(m));
            });
            selectPlaylistMnu.getItems().add(m);
        }
    }
    public void loadPlaylist(int index) {
        Player.setCurrentPlaylist(index);

        Playlist p = Player.getCurrentPlaylist();
        
        try {
            p.loadSongs();
        } catch (Exception ignore){}
        
        playlistNameTxtBox.setText(p.getName());
        playlistTotalMinsLbl.setText(p.getTotalTimeStamp());
        playlistSongCntLbl.setText(String.valueOf(p.getSongs().size()));
        updateSongLV();
        songLV.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> onSongSelect());
    }
    @FXML
    public void savePlaylist() throws FileNotFoundException, IOException {
        Playlist p = Player.getCurrentPlaylist();
        
        p.setName(playlistNameTxtBox.getText());
        p.saveSongs();
    }
    @FXML
    public void addSong() throws FileNotFoundException, IOException, UnsupportedAudioFileException {
        if (Player.getCurrentPlaylist() != null){
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new ExtensionFilter("Audio Files", "*.wav", "*.mp3", "*.ogg"));
            File f = fc.showOpenDialog(App.getStage());

            updateSongControls(Player.getCurrentPlaylist().importSong(f));
            updateSongLV();
        } 
        else {
            noPlaylistSelectedAlert.show();
        }
    }
    void updateSongControls(Song s){
        Map<SongMetadata, String> data = s.getMetadata();
            
        songNameTxtArea.setText(data.get(SongMetadata.NAME));
        songArtistTxtArea.setText(data.get(SongMetadata.ARTIST));
        donationURLTxtArea.setText(data.get(SongMetadata.DONATION_URL));
        songTimeLbl.setText(data.get(SongMetadata.DURATION));
        songPathTxtArea.setText(data.get(SongMetadata.PATH));
    }
    @FXML
    public void deleteSong() {
        int index = getSelectedSongIndex();

        if (index != -1){
            Player.getCurrentPlaylist().getSongs().remove(index);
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
        Playlist p = Player.getCurrentPlaylist();
        
        if (!p.getSongs().isEmpty()){
            updateSongControls(p.getSong(getSelectedSongIndex()));
        }
    }
    @FXML 
    public void saveSong() throws UnsupportedAudioFileException, IOException {
        Playlist p = Player.getCurrentPlaylist();
        int index = getSelectedSongIndex();

        if (index != -1){
            String rawDuration = String.valueOf(
                Song.getRawDuration(
                    new File(
                        songPathTxtArea.getText()
                    )
                )
            );
            Map<SongMetadata, String> s = p.getSong(index).getMetadata();

            s.replace(SongMetadata.NAME, songNameTxtArea.getText());
            s.replace(SongMetadata.ARTIST, songArtistTxtArea.getText());
            s.replace(SongMetadata.DONATION_URL, donationURLTxtArea.getText());
            s.replace(SongMetadata.PATH, songPathTxtArea.getText());
            s.replace(SongMetadata.DURATION, songTimeLbl.getText());
            s.replace(SongMetadata.RAW_DURATION, rawDuration);
        }
        else {
            noSongSelectedAlert.show();
        }
    }
    @FXML 
    public void deletePlaylist() {
        if (Player.getCurrentPlaylist() == null){
            noPlaylistSelectedAlert.show();
            return;
        }
        confirmDeleteAlert.showAndWait().ifPresent(response -> {
            if (response.equals(ButtonType.OK)) {
                Player.deletePlaylist(Player.getCurrentPlaylist());
                playlistNameTxtBox.clear();
                playlistSongCntLbl.setText("Song Count: 0");
                playlistTotalMinsLbl.setText("Total Minutes: 0");
                songLV.getItems().clear();
            }
        });
    }
    @FXML 
    public void createPlaylist() throws FileNotFoundException, IOException {
        Player.addPlaylist();
        loadPlaylist(Player.getPlaylists().size() - 1);
    }
    @FXML 
    public void importPlaylist() throws FileNotFoundException, IOException {
        Player.addPlaylist(App.getStage());
        loadPlaylist(Player.getPlaylists().size() - 1);
    }
    public Controller(){
        try {
            initalize();
        } catch (Exception e){
            e.printStackTrace();
        }
    }
    public void updateSongLV(){
        songLV.getItems().setAll(Player.getCurrentPlaylist().getSongs());
    }
    public int getSelectedSongIndex(){
        return songLV.getSelectionModel().getSelectedIndex();
    }
}
