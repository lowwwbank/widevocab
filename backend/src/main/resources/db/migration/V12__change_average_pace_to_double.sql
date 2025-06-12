ALTER TABLE user_dictionaries
    DROP COLUMN average_pace_per_day;

ALTER TABLE user_dictionaries
    ADD average_pace_per_day DOUBLE PRECISION;