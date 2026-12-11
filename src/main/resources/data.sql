-- Seed data so the API returns something on the first run.
INSERT INTO vessel_visit (vessel_name, imo_number, berth_code, eta, etd, status) VALUES
    ('MSC Aria',   'IMO9811000', 'B12', '2026-12-12 06:00:00', '2026-12-13 18:00:00', 'SCHEDULED'),
    ('Ever Given', 'IMO9811001', 'B07', '2026-12-12 09:30:00', '2026-12-12 22:00:00', 'ARRIVED'),
    ('CMA Ceti',   'IMO9811002', 'B03', '2026-12-14 04:15:00', '2026-12-15 10:00:00', 'SCHEDULED'),
    ('Maersk Titan', 'IMO9811003', 'B15', '2026-12-10 11:00:00', '2026-12-11 08:00:00', 'DEPARTED');
