package com.bigdata.dashboard.repository;

import com.bigdata.dashboard.entity.EnvironmentalScore;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EnvironmentalScoreRepository extends CassandraRepository<EnvironmentalScore, String> {
}
