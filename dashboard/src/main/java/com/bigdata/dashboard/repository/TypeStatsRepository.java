package com.bigdata.dashboard.repository;

import com.bigdata.dashboard.entity.TypeStats;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TypeStatsRepository extends CassandraRepository<TypeStats, String> {
}
