-- NutriCent migration 004
-- Align cloud schema with current Android registration metadata and Room entities.
-- Run after 001_initial_schema.sql, 002_rls_policies.sql and 003_indexes.sql.

-- Ensure monthly_budget exists, regardless of previous schema state.
DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'profiles'
          AND column_name = 'daily_budget'
    ) AND NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'profiles'
          AND column_name = 'monthly_budget'
    ) THEN
        ALTER TABLE public.profiles
        RENAME COLUMN daily_budget TO monthly_budget;

    ELSIF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'profiles'
          AND column_name = 'monthly_budget'
    ) THEN
        ALTER TABLE public.profiles
        ADD COLUMN monthly_budget BIGINT;
    END IF;
END $$;

ALTER TABLE public.profiles
ALTER COLUMN monthly_budget TYPE BIGINT;
-- 2) Align enum-like values with RegisterViewModel: lowercase values.
ALTER TABLE public.profiles
    DROP CONSTRAINT IF EXISTS profiles_sex_check;

ALTER TABLE public.profiles
    DROP CONSTRAINT IF EXISTS profiles_activity_level_check;

ALTER TABLE public.profiles
    ADD CONSTRAINT profiles_sex_check
    CHECK (sex IS NULL OR sex IN ('male', 'female'));

ALTER TABLE public.profiles
    ADD CONSTRAINT profiles_activity_level_check
    CHECK (
        activity_level IS NULL OR
        activity_level IN ('sedentary', 'light', 'moderate', 'active')
    );

-- 3) Align weight_logs with WeightLogEntity.
ALTER TABLE public.weight_logs
    ADD COLUMN IF NOT EXISTS notes TEXT NOT NULL DEFAULT '';

ALTER TABLE public.weight_logs
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

ALTER TABLE public.weight_logs
    ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN NOT NULL DEFAULT FALSE;

-- 4) Ensure food_logs has the columns required by FoodLogEntity.
-- created_at already exists in migration 001; this is defensive for older deployments.
ALTER TABLE public.food_logs
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

ALTER TABLE public.food_logs
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

ALTER TABLE public.food_logs
    ADD COLUMN IF NOT EXISTS is_homemade BOOLEAN NOT NULL DEFAULT FALSE;

-- 5) Create profile automatically when a Supabase Auth user is created.
-- SECURITY DEFINER lets the trigger write the profile during signup before a client session exists.
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
BEGIN
    INSERT INTO public.profiles (
        id,
        full_name,
        email,
        height,
        current_weight,
        target_weight,
        age,
        sex,
        activity_level,
        daily_calorie_target,
        monthly_budget,
        created_at,
        updated_at
    )
    VALUES (
        NEW.id,
        COALESCE(NEW.raw_user_meta_data ->> 'full_name', ''),
        NEW.email,
        NULLIF(NEW.raw_user_meta_data ->> 'height', '')::NUMERIC,
        NULLIF(NEW.raw_user_meta_data ->> 'current_weight', '')::NUMERIC,
        NULLIF(NEW.raw_user_meta_data ->> 'target_weight', '')::NUMERIC,
        NULLIF(NEW.raw_user_meta_data ->> 'age', '')::INTEGER,
        NULLIF(NEW.raw_user_meta_data ->> 'sex', ''),
        NULLIF(NEW.raw_user_meta_data ->> 'activity_level', ''),
        NULLIF(NEW.raw_user_meta_data ->> 'daily_calorie_target', '')::INTEGER,
        NULLIF(NEW.raw_user_meta_data ->> 'monthly_budget', '')::BIGINT,
        NOW(),
        NOW()
    )
    ON CONFLICT (id) DO UPDATE SET
        full_name = EXCLUDED.full_name,
        email = EXCLUDED.email,
        height = EXCLUDED.height,
        current_weight = EXCLUDED.current_weight,
        target_weight = EXCLUDED.target_weight,
        age = EXCLUDED.age,
        sex = EXCLUDED.sex,
        activity_level = EXCLUDED.activity_level,
        daily_calorie_target = EXCLUDED.daily_calorie_target,
        monthly_budget = EXCLUDED.monthly_budget,
        updated_at = NOW();

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;

CREATE TRIGGER on_auth_user_created
AFTER INSERT ON auth.users
FOR EACH ROW
EXECUTE FUNCTION public.handle_new_user();

COMMIT;
