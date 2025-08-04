CREATE TABLE tier_config
(
    id    BIGINT NOT NULL,
    min   INT    NULL,
    max   INT    NULL,
    price DOUBLE NULL,
    CONSTRAINT pk_tierconfig PRIMARY KEY (id)
);