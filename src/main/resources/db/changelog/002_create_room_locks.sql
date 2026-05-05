-- Used to lock process. Can be removed once table with rooms exists
CREATE TABLE room_lock (
    room_number INTEGER PRIMARY KEY
);

INSERT INTO room_lock (room_number)
VALUES (100), (101), (102), (103), (104),
        (200), (201), (202), (203), (204),
        (300), (301), (302), (303), (304),
        (400), (401), (402), (403), (404)
;