DROP TABLE IF EXISTS vessel_visit;

CREATE TABLE vessel_visit (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    vessel_name VARCHAR(80)  NOT NULL,
    imo_number  VARCHAR(10)  NOT NULL,
    berth_code  VARCHAR(10)  NOT NULL,
    eta         TIMESTAMP    NOT NULL,
    etd         TIMESTAMP    NOT NULL,
    status      VARCHAR(20)  NOT NULL,
    CONSTRAINT uk_vessel_visit_imo_number UNIQUE (imo_number),
    CONSTRAINT ck_vessel_visit_status
        CHECK (status IN ('SCHEDULED', 'ARRIVED', 'DEPARTED', 'CANCELLED'))
);
