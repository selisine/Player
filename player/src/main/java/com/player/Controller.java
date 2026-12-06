package com.player;

import java.io.EOFException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

/**
	@author Ellie Pike, selisine@duck.com
*/ 
public class Controller {
    @FXML
    VBox songValsVBox;
    @FXML
    TextArea songNameTxtBox;
    @FXML
    TextArea songArtistTxtBox;
    @FXML
    TextArea songDonationURLTxtBox;
    @FXML
    TextArea songMinsTxtBox;
    @FXML 
    TextArea songPathTxtBox;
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
    Alert noSelectionAlert = new Alert(AlertType.ERROR, "Nothing selected!");  
	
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
        Player.getCurrentPlaylist().saveSongs();
    }
    @FXML
    public void addSong() throws FileNotFoundException, IOException {
        if (Player.getCurrentPlaylist() != null){
            Player.getCurrentPlaylist().importSong(App.getStage());
            updateSongLV();
        } 
        else {
            noSelectionAlert.show();
        }
    }
    @FXML
    public void deleteSong() {
        int index = getSelectedSongIndex();

        if (index != -1){
            Player.getCurrentPlaylist().getSongs().remove(index);
            updateSongLV();
            songNameTxtBox.clear();
            songArtistTxtBox.clear();
            songDonationURLTxtBox.clear();
            songMinsTxtBox.clear();
            songPathTxtBox.clear();
        }
        else {
            noSelectionAlert.show();
        }
    }
    @FXML
    public void onSongSelect() {
        Playlist p = Player.getCurrentPlaylist();
        
        if (!p.getSongs().isEmpty()){
            Song s = p.getSong(getSelectedSongIndex());
            
            songNameTxtBox.setText(s.getName());
            songArtistTxtBox.setText(s.getArtist());
            songDonationURLTxtBox.setText(s.getArtistURL());
            songMinsTxtBox.setText(s.getTimeStamp());
            songPathTxtBox.setText(s.getPath());
        }
    }
    @FXML 
    public void saveSong() {
        Playlist p = Player.getCurrentPlaylist();
        int index = getSelectedSongIndex();

        if (index != -1){
            Song s = p.getSong(index);

            s.setName(songNameTxtBox.getText());
            s.setArtist(songArtistTxtBox.getText());
            s.setDonationURL(songDonationURLTxtBox.getText());
            // s.setSeconds(0); TODO Find how to handle timestamps on frontend
            s.setPath(songPathTxtBox.getText());
        }
        else {
            noSelectionAlert.show();
        }
    }
    @FXML 
    public void deletePlaylist() {
        if (Player.getCurrentPlaylist() == null){
            noSelectionAlert.show();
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
