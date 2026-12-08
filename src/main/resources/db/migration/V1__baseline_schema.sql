-- Flyway V1: baseline schema for Smart Tourism (generated from JPA model via pg_dump).
-- Prefer a new V2__/Vn__ migration for subsequent schema changes.

CREATE EXTENSION IF NOT EXISTS vector;


CREATE TABLE public.access_policies (
    id uuid NOT NULL,
    action character varying(255) NOT NULL,
    effect character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    resource character varying(255) NOT NULL
);

CREATE TABLE public.accommodations (
    check_in_hour integer,
    check_out_hour integer,
    manager_sub character varying(255),
    star_rating integer,
    id uuid NOT NULL,
    CONSTRAINT accommodations_star_rating_check CHECK (((star_rating <= 5) AND (star_rating >= 1)))
);

CREATE TABLE public.addresses (
    id uuid NOT NULL,
    city character varying(255),
    country character varying(255),
    postal_code character varying(255),
    region character varying(255),
    street character varying(255)
);

CREATE TABLE public.administrators (
    department character varying(255) NOT NULL,
    id uuid NOT NULL
);

CREATE TABLE public.agent_sessions (
    id uuid NOT NULL,
    ended_at timestamp(6) without time zone,
    session_reference character varying(255) NOT NULL,
    started_at timestamp(6) without time zone,
    status character varying(255),
    ai_travel_agent_id uuid NOT NULL,
    tourist_id uuid NOT NULL
);

CREATE TABLE public.ai_travel_agents (
    id uuid NOT NULL,
    active boolean NOT NULL,
    model character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    purpose character varying(255)
);

CREATE TABLE public.attractions (
    attraction_type character varying(255),
    entrance_fee numeric(10,2),
    estimated_visit_minutes integer,
    id uuid NOT NULL
);

CREATE TABLE public.audit_logs (
    id uuid NOT NULL,
    action character varying(255) NOT NULL,
    actor_id uuid,
    actor_type character varying(255) NOT NULL,
    correlation_id character varying(255),
    outcome character varying(255),
    resource character varying(255) NOT NULL,
    event_timestamp timestamp(6) without time zone NOT NULL,
    ai_travel_agent_id uuid,
    user_id uuid
);

CREATE TABLE public.bookable_offerings (
    id uuid NOT NULL,
    active boolean NOT NULL,
    base_price numeric(12,2) NOT NULL,
    currency character varying(10),
    description text,
    title character varying(255) NOT NULL,
    tourism_place_id uuid NOT NULL
);

CREATE TABLE public.booking_items (
    id uuid NOT NULL,
    quantity integer NOT NULL,
    subtotal numeric(12,2) NOT NULL,
    unit_price numeric(12,2) NOT NULL,
    bookable_offering_id uuid NOT NULL,
    booking_id uuid NOT NULL,
    CONSTRAINT booking_items_quantity_check CHECK ((quantity >= 1))
);

CREATE TABLE public.bookings (
    id uuid NOT NULL,
    booking_date timestamp(6) without time zone,
    currency character varying(10),
    reference character varying(255) NOT NULL,
    status character varying(255) NOT NULL,
    total_amount numeric(12,2),
    tourist_id uuid NOT NULL,
    CONSTRAINT bookings_status_check CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'CONFIRMED'::character varying, 'CANCELLED'::character varying, 'COMPLETED'::character varying, 'REFUNDED'::character varying])::text[])))
);

CREATE TABLE public.consents (
    id uuid NOT NULL,
    expires_at timestamp(6) without time zone,
    granted boolean NOT NULL,
    granted_at timestamp(6) without time zone,
    purpose character varying(255) NOT NULL,
    user_id uuid NOT NULL
);

CREATE TABLE public.destinations (
    id uuid NOT NULL,
    active boolean NOT NULL,
    latitude numeric(10,7),
    longitude numeric(10,7),
    timezone character varying(255),
    climate character varying(255),
    country character varying(255) NOT NULL,
    description text,
    name character varying(255) NOT NULL,
    region character varying(255)
);

CREATE TABLE public.dining_offers (
    meal_type character varying(255),
    seating_capacity integer,
    id uuid NOT NULL
);

CREATE TABLE public.external_api_integrations (
    id uuid NOT NULL,
    active boolean NOT NULL,
    api_type character varying(255),
    base_url character varying(255) NOT NULL,
    provider_name character varying(255) NOT NULL
);

CREATE TABLE public.itineraries (
    id uuid NOT NULL,
    created_at timestamp(6) without time zone,
    title character varying(255) NOT NULL,
    total_duration integer,
    trip_id uuid NOT NULL
);

CREATE TABLE public.itinerary_destinations (
    itinerary_id uuid NOT NULL,
    destination_id uuid NOT NULL
);

CREATE TABLE public.itinerary_items (
    id uuid NOT NULL,
    end_time timestamp(6) without time zone,
    notes text,
    item_sequence integer NOT NULL,
    start_time timestamp(6) without time zone,
    booking_id uuid,
    itinerary_id uuid NOT NULL,
    tourism_place_id uuid NOT NULL,
    CONSTRAINT itinerary_items_item_sequence_check CHECK ((item_sequence >= 1))
);

CREATE TABLE public.mcp_server_external_apis (
    mcp_server_id uuid NOT NULL,
    external_api_id uuid NOT NULL
);

CREATE TABLE public.mcp_servers (
    id uuid NOT NULL,
    active boolean NOT NULL,
    endpoint character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    protocol_version character varying(255)
);

CREATE TABLE public.mcp_tools (
    id uuid NOT NULL,
    description text,
    input_schema text,
    name character varying(255) NOT NULL,
    required_scope character varying(255),
    mcp_server_id uuid NOT NULL
);

CREATE TABLE public.media (
    id uuid NOT NULL,
    caption character varying(255),
    file_url character varying(255) NOT NULL,
    media_type character varying(255),
    tourism_place_id uuid NOT NULL
);

CREATE TABLE public.notifications (
    id uuid NOT NULL,
    channel character varying(255),
    message text NOT NULL,
    is_read boolean NOT NULL,
    sent_at timestamp(6) without time zone,
    title character varying(255) NOT NULL,
    user_id uuid NOT NULL
);

CREATE TABLE public.payments (
    id uuid NOT NULL,
    amount numeric(12,2) NOT NULL,
    currency character varying(10),
    method character varying(255) NOT NULL,
    paid_at timestamp(6) without time zone,
    status character varying(255) NOT NULL,
    transaction_reference character varying(255) NOT NULL,
    booking_id uuid NOT NULL,
    CONSTRAINT payments_method_check CHECK (((method)::text = ANY ((ARRAY['CARD'::character varying, 'BANK_TRANSFER'::character varying, 'DIGITAL_WALLET'::character varying, 'CASH'::character varying])::text[]))),
    CONSTRAINT payments_status_check CHECK (((status)::text = ANY ((ARRAY['INITIATED'::character varying, 'AUTHORIZED'::character varying, 'PAID'::character varying, 'FAILED'::character varying, 'REFUNDED'::character varying])::text[])))
);

CREATE TABLE public.permissions (
    id uuid NOT NULL,
    action character varying(255) NOT NULL,
    resource character varying(255) NOT NULL
);

CREATE TABLE public.recommendations (
    id uuid NOT NULL,
    algorithm character varying(255),
    confidence_score numeric(5,4),
    explanation text,
    generated_at timestamp(6) without time zone,
    itinerary_id uuid,
    tourism_place_id uuid NOT NULL,
    trip_id uuid
);

CREATE TABLE public.restaurants (
    cuisine_type character varying(255),
    price_range character varying(255),
    reservation_required boolean NOT NULL,
    id uuid NOT NULL
);

CREATE TABLE public.reviews (
    id uuid NOT NULL,
    comment text,
    created_at timestamp(6) without time zone,
    rating integer NOT NULL,
    verified_visit boolean NOT NULL,
    tourism_place_id uuid NOT NULL,
    tourist_id uuid NOT NULL,
    CONSTRAINT reviews_rating_check CHECK (((rating <= 5) AND (rating >= 1)))
);

CREATE TABLE public.role_permissions (
    id uuid NOT NULL,
    permission_id uuid NOT NULL,
    role_id uuid NOT NULL
);

CREATE TABLE public.roles (
    id uuid NOT NULL,
    description character varying(255),
    name character varying(255) NOT NULL
);

CREATE TABLE public.room_offers (
    available_rooms integer,
    capacity integer,
    room_type character varying(255),
    id uuid NOT NULL
);

CREATE TABLE public.tool_executions (
    id uuid NOT NULL,
    duration_ms integer,
    executed_at timestamp(6) without time zone,
    execution_status character varying(255),
    input_parameters text,
    output_result text,
    access_policy_id uuid NOT NULL,
    agent_session_id uuid NOT NULL,
    external_api_integration_id uuid,
    mcp_tool_id uuid NOT NULL
);

CREATE TABLE public.tour_guides (
    biography text,
    hourly_rate numeric(10,2),
    license_number character varying(255) NOT NULL,
    verified boolean NOT NULL,
    id uuid NOT NULL
);

CREATE TABLE public.tour_offer_guides (
    tour_offer_id uuid NOT NULL,
    tour_guide_id uuid NOT NULL
);

CREATE TABLE public.tour_offers (
    duration_minutes integer,
    language character varying(255),
    maximum_participants integer,
    id uuid NOT NULL
);

CREATE TABLE public.tourism_places (
    id uuid NOT NULL,
    active boolean NOT NULL,
    average_rating numeric(3,2),
    category character varying(255),
    latitude numeric(10,7),
    longitude numeric(10,7),
    timezone character varying(255),
    description text,
    name character varying(255) NOT NULL,
    opening_hours character varying(255),
    destination_id uuid,
    address_id uuid,
    tourism_provider_id uuid
);

CREATE TABLE public.tourism_providers (
    provider_type character varying(31) NOT NULL,
    id uuid NOT NULL,
    business_name character varying(255) NOT NULL,
    email character varying(255),
    phone character varying(255),
    registration_number character varying(255) NOT NULL,
    verified boolean NOT NULL,
    certification character varying(255),
    specialization character varying(255),
    service_area character varying(255),
    transport_type character varying(255),
    address_id uuid,
    CONSTRAINT tourism_providers_provider_type_check CHECK (((provider_type)::text = ANY ((ARRAY['GENERAL_PROVIDER'::character varying, 'TOUR_OPERATOR'::character varying, 'TRANSPORT_OPERATOR'::character varying])::text[])))
);

CREATE TABLE public.tourist_ai_agents (
    tourist_id uuid NOT NULL,
    agent_id uuid NOT NULL
);

CREATE TABLE public.tourists (
    nationality character varying(255),
    preferred_language character varying(255),
    travel_preferences text,
    id uuid NOT NULL
);

CREATE TABLE public.transport_offers (
    available_seats integer,
    departure_time timestamp(6) without time zone,
    destination character varying(255),
    origin character varying(255),
    id uuid NOT NULL
);

CREATE TABLE public.travel_preferences (
    id uuid NOT NULL,
    category character varying(255) NOT NULL,
    preference_value character varying(255) NOT NULL,
    priority integer,
    tourist_id uuid NOT NULL
);

CREATE TABLE public.trips (
    id uuid NOT NULL,
    currency character varying(10),
    end_date date,
    estimated_budget numeric(12,2),
    start_date date,
    status character varying(255) NOT NULL,
    title character varying(255) NOT NULL,
    agent_session_id uuid,
    tourist_id uuid NOT NULL,
    CONSTRAINT trips_status_check CHECK (((status)::text = ANY ((ARRAY['DRAFT'::character varying, 'PLANNED'::character varying, 'CONFIRMED'::character varying, 'IN_PROGRESS'::character varying, 'COMPLETED'::character varying, 'CANCELLED'::character varying])::text[])))
);

CREATE TABLE public.user_roles (
    id uuid NOT NULL,
    assigned_at timestamp(6) without time zone,
    role_id uuid NOT NULL,
    user_id uuid NOT NULL
);

CREATE TABLE public.users (
    id uuid NOT NULL,
    active boolean NOT NULL,
    created_at timestamp(6) without time zone,
    email character varying(255) NOT NULL,
    first_name character varying(255),
    last_name character varying(255),
    password character varying(255),
    phone character varying(255),
    username character varying(255) NOT NULL,
    keycloak_sub character varying(255)
);

ALTER TABLE ONLY public.access_policies
    ADD CONSTRAINT access_policies_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.accommodations
    ADD CONSTRAINT accommodations_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.addresses
    ADD CONSTRAINT addresses_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.administrators
    ADD CONSTRAINT administrators_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.agent_sessions
    ADD CONSTRAINT agent_sessions_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.ai_travel_agents
    ADD CONSTRAINT ai_travel_agents_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.attractions
    ADD CONSTRAINT attractions_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.audit_logs
    ADD CONSTRAINT audit_logs_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.bookable_offerings
    ADD CONSTRAINT bookable_offerings_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.booking_items
    ADD CONSTRAINT booking_items_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.consents
    ADD CONSTRAINT consents_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.destinations
    ADD CONSTRAINT destinations_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.dining_offers
    ADD CONSTRAINT dining_offers_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.external_api_integrations
    ADD CONSTRAINT external_api_integrations_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.itineraries
    ADD CONSTRAINT itineraries_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.itinerary_destinations
    ADD CONSTRAINT itinerary_destinations_pkey PRIMARY KEY (itinerary_id, destination_id);

ALTER TABLE ONLY public.itinerary_items
    ADD CONSTRAINT itinerary_items_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.mcp_server_external_apis
    ADD CONSTRAINT mcp_server_external_apis_pkey PRIMARY KEY (mcp_server_id, external_api_id);

ALTER TABLE ONLY public.mcp_servers
    ADD CONSTRAINT mcp_servers_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.mcp_tools
    ADD CONSTRAINT mcp_tools_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.media
    ADD CONSTRAINT media_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.notifications
    ADD CONSTRAINT notifications_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT payments_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.permissions
    ADD CONSTRAINT permissions_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.recommendations
    ADD CONSTRAINT recommendations_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.restaurants
    ADD CONSTRAINT restaurants_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.reviews
    ADD CONSTRAINT reviews_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.role_permissions
    ADD CONSTRAINT role_permissions_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.room_offers
    ADD CONSTRAINT room_offers_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.tool_executions
    ADD CONSTRAINT tool_executions_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.tour_guides
    ADD CONSTRAINT tour_guides_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.tour_offer_guides
    ADD CONSTRAINT tour_offer_guides_pkey PRIMARY KEY (tour_offer_id, tour_guide_id);

ALTER TABLE ONLY public.tour_offers
    ADD CONSTRAINT tour_offers_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.tourism_places
    ADD CONSTRAINT tourism_places_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.tourism_providers
    ADD CONSTRAINT tourism_providers_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.tourist_ai_agents
    ADD CONSTRAINT tourist_ai_agents_pkey PRIMARY KEY (tourist_id, agent_id);

ALTER TABLE ONLY public.tourists
    ADD CONSTRAINT tourists_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.transport_offers
    ADD CONSTRAINT transport_offers_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.travel_preferences
    ADD CONSTRAINT travel_preferences_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.trips
    ADD CONSTRAINT trips_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.tourism_places
    ADD CONSTRAINT uk710p3ji50rjw6x1lmu8ovnyxb UNIQUE (address_id);

ALTER TABLE ONLY public.agent_sessions
    ADD CONSTRAINT ukg7ig9kmqg0033hx3lbrlhd5b9 UNIQUE (session_reference);

ALTER TABLE ONLY public.access_policies
    ADD CONSTRAINT ukgnnin8m250py6cpr77j36usy UNIQUE (name);

ALTER TABLE ONLY public.tourism_providers
    ADD CONSTRAINT ukgrhg8xanhgj2ld1a6oar4x5t2 UNIQUE (registration_number);

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uki59i4040183blfun1fawacprx UNIQUE (keycloak_sub);

ALTER TABLE ONLY public.tour_guides
    ADD CONSTRAINT ukm9hh1ukkrinj6t0736nd1da43 UNIQUE (license_number);

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT ukpki3ddx1043pwavq8ijbqcxkw UNIQUE (reference);

ALTER TABLE ONLY public.tourism_providers
    ADD CONSTRAINT ukpturbo1pfdqawdhrvgopt2s13 UNIQUE (address_id);

ALTER TABLE ONLY public.users
    ADD CONSTRAINT ukr43af9ap4edm43mmtq01oddj6 UNIQUE (username);

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT ukrwn36natqiwaseu5c3jvaun3 UNIQUE (transaction_reference);

ALTER TABLE ONLY public.mcp_servers
    ADD CONSTRAINT uktdan0087ys2dsfvl2ebugl227 UNIQUE (name);

ALTER TABLE ONLY public.users
    ADD CONSTRAINT unique_email UNIQUE (email);

ALTER TABLE ONLY public.permissions
    ADD CONSTRAINT unique_resource_action UNIQUE (resource, action);

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT unique_role_name UNIQUE (name);

ALTER TABLE ONLY public.user_roles
    ADD CONSTRAINT user_roles_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.tourism_places
    ADD CONSTRAINT fk13y084qjq2fc5e7voups09d6x FOREIGN KEY (destination_id) REFERENCES public.destinations(id);

ALTER TABLE ONLY public.reviews
    ADD CONSTRAINT fk1h5nnlgfkflftmw9axw32ungc FOREIGN KEY (tourism_place_id) REFERENCES public.tourism_places(id);

ALTER TABLE ONLY public.mcp_tools
    ADD CONSTRAINT fk2axrmxwi4vu0eklc0rxktsnlt FOREIGN KEY (mcp_server_id) REFERENCES public.mcp_servers(id);

ALTER TABLE ONLY public.tourist_ai_agents
    ADD CONSTRAINT fk2eit9usyqfk1xdoky4k0ywqxl FOREIGN KEY (tourist_id) REFERENCES public.tourists(id);

ALTER TABLE ONLY public.trips
    ADD CONSTRAINT fk2so5lydfry0l5g4mf8sctd81t FOREIGN KEY (agent_session_id) REFERENCES public.agent_sessions(id);

ALTER TABLE ONLY public.tour_guides
    ADD CONSTRAINT fk39xo7e9i0m9scpgh4eta1keox FOREIGN KEY (id) REFERENCES public.users(id);

ALTER TABLE ONLY public.administrators
    ADD CONSTRAINT fk3w6wcfo04i0l5sfxgcf6iq0yh FOREIGN KEY (id) REFERENCES public.users(id);

ALTER TABLE ONLY public.tool_executions
    ADD CONSTRAINT fk3wyli9s2wb4j2sqtp3tpq6ujd FOREIGN KEY (external_api_integration_id) REFERENCES public.external_api_integrations(id);

ALTER TABLE ONLY public.tourist_ai_agents
    ADD CONSTRAINT fk4mnipot34ca60csew5am2udkb FOREIGN KEY (agent_id) REFERENCES public.ai_travel_agents(id);

ALTER TABLE ONLY public.tool_executions
    ADD CONSTRAINT fk4tf0you2r27w7wpkyja5x2pgs FOREIGN KEY (agent_session_id) REFERENCES public.agent_sessions(id);

ALTER TABLE ONLY public.tour_offer_guides
    ADD CONSTRAINT fk51ktdgw01qwjbcetb4qws1x2o FOREIGN KEY (tour_offer_id) REFERENCES public.tour_offers(id);

ALTER TABLE ONLY public.recommendations
    ADD CONSTRAINT fk590e2fxl50t5tewaw1ijfj7fp FOREIGN KEY (itinerary_id) REFERENCES public.itineraries(id);

ALTER TABLE ONLY public.itineraries
    ADD CONSTRAINT fk5x0i0sik3lh1hn5mt3ssifga5 FOREIGN KEY (trip_id) REFERENCES public.trips(id);

ALTER TABLE ONLY public.itinerary_items
    ADD CONSTRAINT fk63ilyr4wi2et2jfkh39ugt7ln FOREIGN KEY (booking_id) REFERENCES public.bookings(id);

ALTER TABLE ONLY public.travel_preferences
    ADD CONSTRAINT fk6rw58pn3rp1h9iyj4teh41dho FOREIGN KEY (tourist_id) REFERENCES public.tourists(id);

ALTER TABLE ONLY public.reviews
    ADD CONSTRAINT fk73u7atq8oagbwr8r5nnp8kkia FOREIGN KEY (tourist_id) REFERENCES public.tourists(id);

ALTER TABLE ONLY public.notifications
    ADD CONSTRAINT fk9y21adhxn0ayjhfocscqox7bh FOREIGN KEY (user_id) REFERENCES public.users(id);

ALTER TABLE ONLY public.room_offers
    ADD CONSTRAINT fkbsub3ddpn1xh341hjhjwv4g1d FOREIGN KEY (id) REFERENCES public.bookable_offerings(id);

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT fkc52o2b1jkxttngufqp3t7jr3h FOREIGN KEY (booking_id) REFERENCES public.bookings(id);

ALTER TABLE ONLY public.itinerary_items
    ADD CONSTRAINT fkc60yo48d93wun6tvdserpoqsx FOREIGN KEY (itinerary_id) REFERENCES public.itineraries(id);

ALTER TABLE ONLY public.recommendations
    ADD CONSTRAINT fkcgjqabkjahmpodx5yasba97k3 FOREIGN KEY (trip_id) REFERENCES public.trips(id);

ALTER TABLE ONLY public.itinerary_destinations
    ADD CONSTRAINT fkcunh0avoixja7h1ukp7bnl6nm FOREIGN KEY (itinerary_id) REFERENCES public.itineraries(id);

ALTER TABLE ONLY public.tourism_places
    ADD CONSTRAINT fkdks494pckgbrref0yxujhcotr FOREIGN KEY (tourism_provider_id) REFERENCES public.tourism_providers(id);

ALTER TABLE ONLY public.tourism_providers
    ADD CONSTRAINT fkdnaexut4s470pplg8frse6hyo FOREIGN KEY (address_id) REFERENCES public.addresses(id);

ALTER TABLE ONLY public.itinerary_items
    ADD CONSTRAINT fkdp3a1rab7cnsk317ygbfoa872 FOREIGN KEY (tourism_place_id) REFERENCES public.tourism_places(id);

ALTER TABLE ONLY public.dining_offers
    ADD CONSTRAINT fkdub0t4d0qfl46a1l233pqkltu FOREIGN KEY (id) REFERENCES public.bookable_offerings(id);

ALTER TABLE ONLY public.agent_sessions
    ADD CONSTRAINT fkdy9wfnnogawakp4ualbqlj5sd FOREIGN KEY (tourist_id) REFERENCES public.tourists(id);

ALTER TABLE ONLY public.role_permissions
    ADD CONSTRAINT fkegdk29eiy7mdtefy5c7eirr6e FOREIGN KEY (permission_id) REFERENCES public.permissions(id);

ALTER TABLE ONLY public.media
    ADD CONSTRAINT fkf5k7c294f9b9s39i6f2w8tc1u FOREIGN KEY (tourism_place_id) REFERENCES public.tourism_places(id);

ALTER TABLE ONLY public.user_roles
    ADD CONSTRAINT fkh8ciramu9cc9q3qcqiv4ue8a6 FOREIGN KEY (role_id) REFERENCES public.roles(id);

ALTER TABLE ONLY public.user_roles
    ADD CONSTRAINT fkhfh9dx7w3ubf1co1vdev94g3f FOREIGN KEY (user_id) REFERENCES public.users(id);

ALTER TABLE ONLY public.tool_executions
    ADD CONSTRAINT fkitw3v2rg31b0bq04suhyec6n FOREIGN KEY (access_policy_id) REFERENCES public.access_policies(id);

ALTER TABLE ONLY public.transport_offers
    ADD CONSTRAINT fkj3sg77y9xhnn9lstvsl533haj FOREIGN KEY (id) REFERENCES public.bookable_offerings(id);

ALTER TABLE ONLY public.audit_logs
    ADD CONSTRAINT fkjs4iimve3y0xssbtve5ysyef0 FOREIGN KEY (user_id) REFERENCES public.users(id);

ALTER TABLE ONLY public.agent_sessions
    ADD CONSTRAINT fkk84dfpg4hwnujwp7t63rc6qfh FOREIGN KEY (ai_travel_agent_id) REFERENCES public.ai_travel_agents(id);

ALTER TABLE ONLY public.itinerary_destinations
    ADD CONSTRAINT fkkga7pd17kp9j0s08md461r4ui FOREIGN KEY (destination_id) REFERENCES public.destinations(id);

ALTER TABLE ONLY public.accommodations
    ADD CONSTRAINT fkknwkkdksq99qv808fni0rgn80 FOREIGN KEY (id) REFERENCES public.tourism_places(id);

ALTER TABLE ONLY public.tourists
    ADD CONSTRAINT fkl9gncb5pmbjl6d48pf800ijp7 FOREIGN KEY (id) REFERENCES public.users(id);

ALTER TABLE ONLY public.role_permissions
    ADD CONSTRAINT fkn5fotdgk8d1xvo8nav9uv3muc FOREIGN KEY (role_id) REFERENCES public.roles(id);

ALTER TABLE ONLY public.tourism_places
    ADD CONSTRAINT fknhedy0e9lv1qit1do7v12602l FOREIGN KEY (address_id) REFERENCES public.addresses(id);

ALTER TABLE ONLY public.mcp_server_external_apis
    ADD CONSTRAINT fkp3cr8gefsp2x5yl7u8960v5wy FOREIGN KEY (mcp_server_id) REFERENCES public.mcp_servers(id);

ALTER TABLE ONLY public.attractions
    ADD CONSTRAINT fkpcjbesjwxuxxebdb112mxii17 FOREIGN KEY (id) REFERENCES public.tourism_places(id);

ALTER TABLE ONLY public.tour_offers
    ADD CONSTRAINT fkpijs4q2fobjdcwngdx79k37t2 FOREIGN KEY (id) REFERENCES public.bookable_offerings(id);

ALTER TABLE ONLY public.restaurants
    ADD CONSTRAINT fkpv46tos2pjoth4x4b2osb5mpr FOREIGN KEY (id) REFERENCES public.tourism_places(id);

ALTER TABLE ONLY public.tool_executions
    ADD CONSTRAINT fkq0yco8okjfk2viniehue8a2aa FOREIGN KEY (mcp_tool_id) REFERENCES public.mcp_tools(id);

ALTER TABLE ONLY public.bookable_offerings
    ADD CONSTRAINT fkq5dciucsksuy20cdjn0tdq2a FOREIGN KEY (tourism_place_id) REFERENCES public.tourism_places(id);

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT fkq93j0n675nqkeulyxa0at4mk9 FOREIGN KEY (tourist_id) REFERENCES public.tourists(id);

ALTER TABLE ONLY public.consents
    ADD CONSTRAINT fkqg1anyon46sc4pd953w0v28 FOREIGN KEY (user_id) REFERENCES public.users(id);

ALTER TABLE ONLY public.booking_items
    ADD CONSTRAINT fkr0meqo30mr2xr6peuivyjv9yb FOREIGN KEY (bookable_offering_id) REFERENCES public.bookable_offerings(id);

ALTER TABLE ONLY public.tour_offer_guides
    ADD CONSTRAINT fkrbkjdwikgpwibx6d38kstjadb FOREIGN KEY (tour_guide_id) REFERENCES public.tour_guides(id);

ALTER TABLE ONLY public.mcp_server_external_apis
    ADD CONSTRAINT fkrt7e39edul3npnykxa3hqxocc FOREIGN KEY (external_api_id) REFERENCES public.external_api_integrations(id);

ALTER TABLE ONLY public.booking_items
    ADD CONSTRAINT fkrw74irmyat5c39cnjkn02u99m FOREIGN KEY (booking_id) REFERENCES public.bookings(id);

ALTER TABLE ONLY public.trips
    ADD CONSTRAINT fksuun1sd03x80bpihh7brf8n2k FOREIGN KEY (tourist_id) REFERENCES public.tourists(id);

ALTER TABLE ONLY public.recommendations
    ADD CONSTRAINT fktjuuj70x1o0d4isq2tu38jdxc FOREIGN KEY (tourism_place_id) REFERENCES public.tourism_places(id);

ALTER TABLE ONLY public.audit_logs
    ADD CONSTRAINT fkvi0756rhwdvm3fdmsxqivjh7 FOREIGN KEY (ai_travel_agent_id) REFERENCES public.ai_travel_agents(id);
