package com.bigdata.dashboard.repository;

import com.bigdata.dashboard.entity.CityStats;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CityStatsRepository extends CassandraRepository<CityStats, String> {
}
