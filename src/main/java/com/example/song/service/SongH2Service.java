package com.example.song.service;

import com.example.song.repository.SongRepository;
import com.example.song.model.SongRowMapper;
import com.example.song.model.Song;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SongH2Service implements SongRepository {

    @Autowired
    private JdbcTemplate db;

    @Override
    public ArrayList<Song> getSongs() {
        String sql = "select * from PLAYLIST";
        List<Song> songlist = db.query(sql, new SongRowMapper());
        return new ArrayList<>(songlist);
    }

    @Override
    public Song getSongById(int songId) {
        try {
            String sql = "select * from PLAYLIST where songId = ?";
            return db.queryForObject(sql, new SongRowMapper(), songId);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @Override
    public Song addSong(Song song) {
        String sql1 = "insert into PLAYLIST(songName, lyricist, singer, musicDirector) values (?, ?, ?, ?)";
        db.update(sql1, song.getSongName(), song.getLyricist(), song.getSinger(), song.getMusicDirector());

        String sql2 = "select * from PLAYLIST where songName = ? and lyricist = ? and singer = ? and musicDirector = ?";
        Song savedSong = db.queryForObject(sql2, new SongRowMapper(), song.getSongName(), song.getLyricist(), song.getSinger(), song.getMusicDirector());
        return savedSong;
    }

    @Override
    public Song updateSong(int songId, Song song) {
        try {
            Song existingSong = getSongById(songId);
            
            if (song.getSongName() != null) {
                db.update("update PLAYLIST set songName = ? where songId = ?", song.getSongName(), songId);
            }
            if (song.getLyricist() != null) {
                db.update("update PLAYLIST set lyricist = ? where songId = ?", song.getLyricist(), songId);
            }
            if (song.getSinger() != null) {
                db.update("update PLAYLIST set singer = ? where songId = ?", song.getSinger(), songId);
            }
            if (song.getMusicDirector() != null) {
                db.update("update PLAYLIST set musicDirector = ? where songId = ?", song.getMusicDirector(), songId);
            }
            return getSongById(songId);
            
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @Override
    public void deleteSong(int songId) {
        String sql = "delete from PLAYLIST where songId = ?";
        int count = db.update(sql, songId);
        // if (count == 0) {
        //     throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        // }
    }
}