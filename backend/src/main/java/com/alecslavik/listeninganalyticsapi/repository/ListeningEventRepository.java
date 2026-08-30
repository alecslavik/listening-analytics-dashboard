package com.alecslavik.listeninganalyticsapi.repository;

import com.alecslavik.listeninganalyticsapi.entity.ListeningEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ListeningEventRepository extends JpaRepository<ListeningEvent, Long> {

    @Query("""
        SELECT a.name, COUNT(le)
        FROM ListeningEvent le
        JOIN le.track t
        JOIN t.artist a
        GROUP BY a.name
        ORDER BY COUNT(le) DESC
        """)
    List<Object[]> countPlaysByArtist();

    @Query("""
        SELECT t.name, a.name, COUNT(le)
        FROM ListeningEvent le
        JOIN le.track t
        JOIN t.artist a
        GROUP BY t.name, a.name
        ORDER BY COUNT(le) DESC
        """)
    List<Object[]> countPlaysByTrack();

    @Query("""
        SELECT COALESCE(SUM(t.durationMs), 0)
        FROM ListeningEvent le
        JOIN le.track t
        """)
    Long totalListeningTimeMs();
}