-- WARNING: This schema is for context only and is not meant to be run.
-- Table order and constraints may not be valid for execution.

CREATE TABLE public.spatial_ref_sys (
  srid integer NOT NULL CHECK (srid > 0 AND srid <= 998999),
  auth_name character varying,
  auth_srid integer,
  srtext character varying,
  proj4text character varying,
  CONSTRAINT spatial_ref_sys_pkey PRIMARY KEY (srid)
);
CREATE TABLE public.addresses (
  id character varying NOT NULL,
  street_address character varying,
  city character varying,
  state character varying,
  country character varying,
  pincode character varying,
  geo_location USER-DEFINED,
  CONSTRAINT addresses_pkey PRIMARY KEY (id)
);
CREATE TABLE public.roles (
  id text NOT NULL,
  role_name text NOT NULL UNIQUE,
  CONSTRAINT roles_pkey PRIMARY KEY (id)
);
CREATE TABLE public.users (
  id text NOT NULL,
  email text NOT NULL UNIQUE,
  password_hash text NOT NULL,
  role_id text,
  address_id text UNIQUE,
  dob date NOT NULL,
  created_at timestamp with time zone DEFAULT now(),
  is_active boolean DEFAULT true,
  last_login_at timestamp with time zone,
  profile_photo_url text,
  middle_name text,
  CONSTRAINT users_pkey PRIMARY KEY (id),
  CONSTRAINT users_role_id_fkey FOREIGN KEY (role_id) REFERENCES public.roles(id)
);
CREATE TABLE public.traveller_profiles (
  user_id character varying NOT NULL,
  first_name character varying NOT NULL,
  last_name character varying NOT NULL,
  passport_number character varying,
  phone_number character varying,
  loyalty_points integer DEFAULT 0,
  traveller_code character varying DEFAULT ('TRV'::text || lpad((nextval('traveller_serial_seq'::regclass))::text, 6, '0'::text)) UNIQUE,
  middle_name character varying,
  CONSTRAINT traveller_profiles_pkey PRIMARY KEY (user_id),
  CONSTRAINT traveller_profiles_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id)
);
CREATE TABLE public.partner_profiles (
  user_id text NOT NULL,
  company_name text NOT NULL,
  business_reg_number text,
  commission_rate numeric DEFAULT 10.00,
  contact_person text,
  CONSTRAINT partner_profiles_pkey PRIMARY KEY (user_id),
  CONSTRAINT partner_profiles_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id)
);
CREATE TABLE public.staff_profiles (
  user_id text NOT NULL,
  department text,
  employee_id text UNIQUE,
  hired_at timestamp with time zone DEFAULT now(),
  CONSTRAINT staff_profiles_pkey PRIMARY KEY (user_id),
  CONSTRAINT staff_profiles_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id)
);
CREATE TABLE public.destinations (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  mongo_id character varying NOT NULL UNIQUE,
  name character varying NOT NULL,
  base_price_per_night numeric,
  is_available boolean DEFAULT true,
  rating numeric DEFAULT 0.0,
  created_at timestamp with time zone DEFAULT now(),
  geo_location USER-DEFINED,
  city text,
  country text,
  description text,
  CONSTRAINT destinations_pkey PRIMARY KEY (id)
);
CREATE TABLE public.bookings (
  id character varying NOT NULL,
  traveller_id character varying,
  destination_id uuid,
  partner_id character varying,
  check_in date NOT NULL,
  check_out date NOT NULL,
  total_amount numeric NOT NULL,
  payment_status character varying DEFAULT 'pending'::text CHECK (payment_status::text = ANY (ARRAY['pending'::text, 'paid'::text, 'refunded'::text])),
  booking_date timestamp with time zone DEFAULT now(),
  status text DEFAULT 'confirmed'::text CHECK (status = ANY (ARRAY['confirmed'::text, 'cancelled'::text, 'completed'::text, 'no_show'::text])),
  cancellation_reason text,
  cancelled_at timestamp with time zone,
  CONSTRAINT bookings_pkey PRIMARY KEY (id),
  CONSTRAINT bookings_destination_id_fkey FOREIGN KEY (destination_id) REFERENCES public.destinations(id),
  CONSTRAINT bookings_partner_id_fkey FOREIGN KEY (partner_id) REFERENCES public.users(id),
  CONSTRAINT bookings_traveller_id_fkey FOREIGN KEY (traveller_id) REFERENCES public.users(id)
);
CREATE TABLE public.reviews (
  id text NOT NULL,
  booking_id text,
  traveller_id text,
  rating integer CHECK (rating >= 1 AND rating <= 5),
  comment text,
  created_at timestamp with time zone DEFAULT now(),
  is_flagged boolean DEFAULT false,
  moderation_status text DEFAULT 'pending'::text CHECK (moderation_status = ANY (ARRAY['pending'::text, 'approved'::text, 'rejected'::text])),
  admin_note text,
  CONSTRAINT reviews_pkey PRIMARY KEY (id),
  CONSTRAINT reviews_traveller_id_fkey FOREIGN KEY (traveller_id) REFERENCES public.users(id),
  CONSTRAINT reviews_booking_id_fkey FOREIGN KEY (booking_id) REFERENCES public.bookings(id)
);
CREATE TABLE public.system_audit_events (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  user_id text,
  event_type character varying NOT NULL,
  ip_address character varying,
  description text,
  created_at timestamp with time zone DEFAULT now(),
  severity character varying DEFAULT 'info'::character varying CHECK (severity::text = ANY (ARRAY['info'::character varying, 'warning'::character varying, 'critical'::character varying]::text[])),
  session_id text,
  CONSTRAINT system_audit_events_pkey PRIMARY KEY (id),
  CONSTRAINT system_audit_events_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id)
);
CREATE TABLE public.itineraries (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  creator_id text,
  title text NOT NULL,
  total_budget numeric,
  is_public boolean DEFAULT false,
  created_at timestamp with time zone DEFAULT now(),
  status text DEFAULT 'draft'::text CHECK (status = ANY (ARRAY['draft'::text, 'active'::text, 'completed'::text, 'archived'::text])),
  CONSTRAINT itineraries_pkey PRIMARY KEY (id),
  CONSTRAINT itineraries_creator_id_fkey FOREIGN KEY (creator_id) REFERENCES public.users(id)
);
CREATE TABLE public.itinerary_collaborators (
  itinerary_id uuid NOT NULL,
  user_id text NOT NULL,
  CONSTRAINT itinerary_collaborators_pkey PRIMARY KEY (itinerary_id, user_id),
  CONSTRAINT itinerary_collaborators_itinerary_id_fkey FOREIGN KEY (itinerary_id) REFERENCES public.itineraries(id),
  CONSTRAINT itinerary_collaborators_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id)
);
CREATE TABLE public.itinerary_days (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  itinerary_id uuid,
  day_number integer NOT NULL,
  weather_forecast_summary text,
  CONSTRAINT itinerary_days_pkey PRIMARY KEY (id),
  CONSTRAINT itinerary_days_itinerary_id_fkey FOREIGN KEY (itinerary_id) REFERENCES public.itineraries(id)
);
CREATE TABLE public.itinerary_activities (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  day_id uuid,
  destination_id uuid,
  sequence_order integer NOT NULL,
  estimated_cost numeric DEFAULT 0.00,
  start_time time without time zone,
  end_time time without time zone,
  CONSTRAINT itinerary_activities_pkey PRIMARY KEY (id),
  CONSTRAINT itinerary_activities_day_id_fkey FOREIGN KEY (day_id) REFERENCES public.itinerary_days(id),
  CONSTRAINT itinerary_activities_destination_id_fkey FOREIGN KEY (destination_id) REFERENCES public.destinations(id)
);
CREATE TABLE public.user_preferences (
  user_id text NOT NULL,
  preferred_categories ARRAY,
  budget_tier character varying CHECK (budget_tier::text = ANY (ARRAY['budget'::character varying, 'mid-range'::character varying, 'luxury'::character varying]::text[])),
  last_updated_at timestamp with time zone DEFAULT now(),
  CONSTRAINT user_preferences_pkey PRIMARY KEY (user_id),
  CONSTRAINT user_preferences_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id)
);
CREATE TABLE public.destination_categories (
  id text NOT NULL,
  name text NOT NULL UNIQUE,
  icon_url text,
  description text,
  created_at timestamp with time zone DEFAULT now(),
  CONSTRAINT destination_categories_pkey PRIMARY KEY (id)
);
CREATE TABLE public.destination_category_map (
  destination_id uuid NOT NULL,
  category_id text NOT NULL,
  CONSTRAINT destination_category_map_pkey PRIMARY KEY (destination_id, category_id),
  CONSTRAINT destination_category_map_destination_id_fkey FOREIGN KEY (destination_id) REFERENCES public.destinations(id),
  CONSTRAINT destination_category_map_category_id_fkey FOREIGN KEY (category_id) REFERENCES public.destination_categories(id)
);
CREATE TABLE public.partner_applications (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  user_id text NOT NULL,
  status text DEFAULT 'pending'::text CHECK (status = ANY (ARRAY['pending'::text, 'approved'::text, 'rejected'::text])),
  rejection_reason text,
  reviewed_by text,
  submitted_at timestamp with time zone DEFAULT now(),
  reviewed_at timestamp with time zone,
  CONSTRAINT partner_applications_pkey PRIMARY KEY (id),
  CONSTRAINT partner_applications_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id),
  CONSTRAINT partner_applications_reviewed_by_fkey FOREIGN KEY (reviewed_by) REFERENCES public.users(id)
);
CREATE TABLE public.notifications (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  user_id text NOT NULL,
  type text NOT NULL,
  channel text DEFAULT 'in_app'::text CHECK (channel = ANY (ARRAY['push'::text, 'email'::text, 'sms'::text, 'in_app'::text])),
  title text NOT NULL,
  body text,
  is_read boolean DEFAULT false,
  created_at timestamp with time zone DEFAULT now(),
  CONSTRAINT notifications_pkey PRIMARY KEY (id),
  CONSTRAINT notifications_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id)
);
CREATE TABLE public.feature_flags (
  id text NOT NULL,
  description text,
  is_enabled boolean DEFAULT false,
  enabled_for_roles ARRAY,
  updated_by text,
  updated_at timestamp with time zone DEFAULT now(),
  CONSTRAINT feature_flags_pkey PRIMARY KEY (id),
  CONSTRAINT feature_flags_updated_by_fkey FOREIGN KEY (updated_by) REFERENCES public.users(id)
);
CREATE TABLE public.gdpr_deletion_requests (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  user_id text,
  requested_at timestamp with time zone DEFAULT now(),
  status text DEFAULT 'pending'::text CHECK (status = ANY (ARRAY['pending'::text, 'processing'::text, 'completed'::text])),
  completed_at timestamp with time zone,
  processed_by text,
  CONSTRAINT gdpr_deletion_requests_pkey PRIMARY KEY (id),
  CONSTRAINT gdpr_deletion_requests_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id),
  CONSTRAINT gdpr_deletion_requests_processed_by_fkey FOREIGN KEY (processed_by) REFERENCES public.users(id)
);
CREATE TABLE public.trips (
  id character varying NOT NULL,
  created_at timestamp with time zone NOT NULL DEFAULT now(),
  start_date date,
  end_date date,
  mode_travel character varying NOT NULL,
  destination_id uuid DEFAULT gen_random_uuid(),
  CONSTRAINT trips_pkey PRIMARY KEY (id),
  CONSTRAINT trips_destination_id_fkey FOREIGN KEY (destination_id) REFERENCES public.destinations(id)
);
CREATE TABLE public.trip_members (
  id character varying NOT NULL,
  created_at timestamp with time zone NOT NULL DEFAULT now(),
  trip_id character varying,
  user_id character varying,
  role character varying,
  joined_at timestamp with time zone NOT NULL,
  CONSTRAINT trip_members_pkey PRIMARY KEY (id),
  CONSTRAINT trip_members_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id)
);
CREATE TABLE public.budgets (
  id uuid NOT NULL,
  activity_expense numeric NOT NULL,
  created_at timestamp with time zone,
  currency character varying NOT NULL,
  food_expense numeric NOT NULL,
  stay_expense numeric NOT NULL,
  total_budget numeric NOT NULL,
  transport_expense numeric NOT NULL,
  traveler_id character varying NOT NULL,
  trip_id character varying,
  updated_at timestamp with time zone,
  CONSTRAINT budgets_pkey PRIMARY KEY (id)
);
CREATE TABLE public.trip_instances (
  id character varying NOT NULL,
  created_at timestamp with time zone NOT NULL,
  itinerary_json oid NOT NULL,
  status character varying NOT NULL,
  traveler_id character varying NOT NULL,
  trip_name character varying,
  updated_at timestamp with time zone NOT NULL,
  CONSTRAINT trip_instances_pkey PRIMARY KEY (id)
);
CREATE TABLE public.trip_permissions (
  trip_id character varying NOT NULL,
  traveler_id character varying NOT NULL,
  permission_type character varying NOT NULL CHECK (permission_type::text = ANY (ARRAY['OWNER'::character varying, 'VIEWER'::character varying, 'EDITOR'::character varying]::text[])),
  CONSTRAINT trip_permissions_pkey PRIMARY KEY (traveler_id, trip_id)
);
CREATE TABLE public.trip_share_tokens (
  token character varying NOT NULL,
  created_at timestamp with time zone NOT NULL,
  expires_at timestamp with time zone NOT NULL,
  permission_type character varying NOT NULL CHECK (permission_type::text = ANY (ARRAY['OWNER'::character varying, 'VIEWER'::character varying, 'EDITOR'::character varying]::text[])),
  trip_id character varying NOT NULL,
  updated_at timestamp with time zone NOT NULL,
  CONSTRAINT trip_share_tokens_pkey PRIMARY KEY (token)
);