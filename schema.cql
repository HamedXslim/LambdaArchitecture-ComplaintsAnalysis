//Create keyspace
CREATE KEYSPACE IF NOT EXISTS complaintdatakeyspace WITH replication = {'class':'SimpleStrategy', 'replication_factor':1};

//Create table for all complaints
CREATE TABLE complaintdatakeyspace.complaints (
    id text, 
    city text,
    complaintType text,
    descriptor text,
    borough text,
    timeStamp timestamp, 
    PRIMARY KEY (id)
);

//Create table for complaint statistics by city
CREATE TABLE complaintdatakeyspace.city_stats (
    city text, 
    complaintCount bigint,
    PRIMARY KEY (city)
);

//Create table for complaint statistics by type
CREATE TABLE complaintdatakeyspace.type_stats (
    complaintType text, 
    complaintCount bigint,
    PRIMARY KEY (complaintType)
);

//Create table for environmental impact scores
CREATE TABLE complaintdatakeyspace.environmental_score (
    location text,
    city text,
    score double,
    total_complaints bigint,
    high_impact_count bigint,
    medium_impact_count bigint,
    low_impact_count bigint,
    category text,
    recommendation text,
    PRIMARY KEY (location, city)
);

