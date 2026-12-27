-- Initial West Bengal seed data & configurable platform defaults
INSERT INTO states (id, name, code) VALUES
    ('11111111-1111-1111-1111-111111111101', 'West Bengal', 'WB');

INSERT INTO districts (id, state_id, name) VALUES
    ('22222222-2222-2222-2222-222222222201', '11111111-1111-1111-1111-111111111101', 'Kolkata'),
    ('22222222-2222-2222-2222-222222222202', '11111111-1111-1111-1111-111111111101', 'Howrah'),
    ('22222222-2222-2222-2222-222222222203', '11111111-1111-1111-1111-111111111101', 'Hooghly'),
    ('22222222-2222-2222-2222-222222222204', '11111111-1111-1111-1111-111111111101', 'Purba Bardhaman'),
    ('22222222-2222-2222-2222-222222222205', '11111111-1111-1111-1111-111111111101', 'Paschim Bardhaman'),
    ('22222222-2222-2222-2222-222222222206', '11111111-1111-1111-1111-111111111101', 'Darjeeling'),
    ('22222222-2222-2222-2222-222222222207', '11111111-1111-1111-1111-111111111101', 'Purba Medinipur');

INSERT INTO cities (district_id, name, lat, lng) VALUES
    ('22222222-2222-2222-2222-222222222201', 'Kolkata', 22.5726, 88.3639),
    ('22222222-2222-2222-2222-222222222202', 'Howrah', 22.5958, 88.2636),
    ('22222222-2222-2222-2222-222222222203', 'Dankuni', 22.6815, 88.2995),
    ('22222222-2222-2222-2222-222222222204', 'Bardhaman', 23.2324, 87.8615),
    ('22222222-2222-2222-2222-222222222205', 'Durgapur', 23.5204, 87.3119),
    ('22222222-2222-2222-2222-222222222205', 'Asansol', 23.6739, 86.9524),
    ('22222222-2222-2222-2222-222222222206', 'Siliguri', 26.7271, 88.3953),
    ('22222222-2222-2222-2222-222222222207', 'Haldia', 22.0667, 88.0698);

INSERT INTO vehicle_types (name, min_capacity_tons, max_capacity_tons) VALUES
    ('Tata Ace / Mini Truck', 0.75, 2.0),
    ('14ft Eicher / LCV', 3.0, 5.0),
    ('17ft / 19ft Truck', 6.0, 9.0),
    ('22ft / 24ft Container', 10.0, 15.0),
    ('10-Wheeler Taurus', 16.0, 21.0),
    ('12-Wheeler / 14-Wheeler', 22.0, 32.0),
    ('40ft Trailer', 25.0, 40.0);

INSERT INTO subscription_plans (code, name, price, duration_days, features_json) VALUES
    ('FREE', 'Free Plan', 0.00, 3650, '{"load_posting": true, "load_discovery": true, "direct_contact": true, "negotiation": true}'::jsonb),
    ('PREMIUM', 'Premium Plan', 999.00, 30, '{"priority_listing": true, "advanced_filters": true, "analytics": true}'::jsonb),
    ('ENTERPRISE', 'Enterprise Plan', 4999.00, 30, '{"multi_branch": true, "fleet_analytics": true, "api_access": true}'::jsonb);

INSERT INTO system_settings (setting_key, setting_value) VALUES
    ('marketplace.visibility_policy', 'ALL_REGISTERED'),
    ('subscriptions.enforced', 'false');
