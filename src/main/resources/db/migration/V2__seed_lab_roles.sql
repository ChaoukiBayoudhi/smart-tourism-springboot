-- Lab seed: local governance Role rows aligned with Keycloak realm roles.
-- HTTP authorization still comes from JWT realm roles (Approach B), not these rows.

INSERT INTO public.roles (id, name, description)
SELECT gen_random_uuid(), v.name, v.description
FROM (VALUES
    ('ADMIN', 'Full platform administration'),
    ('HOTEL_MANAGER', 'Owns and manages accommodations'),
    ('TOURISM_OPERATOR', 'Manages destinations and tourism operations'),
    ('TOURIST', 'End-user traveler'),
    ('TOURISM_AGENT', 'AI / service-account agent (isolated from hierarchy)')
) AS v(name, description)
WHERE NOT EXISTS (
    SELECT 1 FROM public.roles r WHERE r.name = v.name
);
