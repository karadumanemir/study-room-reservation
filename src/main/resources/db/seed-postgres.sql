-- Synthetic campus room seed data (RES-21, ORG-04 compliant: zero real personal data)
INSERT INTO rooms (code, name, type, capacity, active) VALUES
    ('SR-101', 'Quiet Study Room 101', 'STUDY_ROOM', 4, TRUE),
    ('SR-102', 'Quiet Study Room 102', 'STUDY_ROOM', 4, TRUE),
    ('SR-103', 'Group Study Room 103', 'STUDY_ROOM', 6, TRUE),
    ('SR-104', 'Group Study Room 104', 'STUDY_ROOM', 6, TRUE),
    ('SR-105', 'Collaboration Room 105', 'STUDY_ROOM', 8, TRUE),
    ('SR-106', 'Collaboration Room 106', 'STUDY_ROOM', 8, TRUE),
    ('SR-107', 'Seminar Study Room 107', 'STUDY_ROOM', 10, TRUE),
    ('SR-108', 'Study Room 108 (Maintenance)', 'STUDY_ROOM', 6, FALSE),
    ('LAB-201', 'Computer Engineering Lab 201', 'LABORATORY', 20, TRUE),
    ('LAB-202', 'Embedded Systems Lab 202', 'LABORATORY', 18, TRUE),
    ('LAB-203', 'Networks and Security Lab 203', 'LABORATORY', 24, TRUE),
    ('LAB-204', 'Robotics Lab 204 (Maintenance)', 'LABORATORY', 16, FALSE)
ON CONFLICT (code) DO NOTHING;