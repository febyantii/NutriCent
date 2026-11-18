
-- ============================================
-- NUTRICENT - INITIAL DATABASE SCHEMA
-- Migration: 001_initial_schema.sql
-- ============================================

CREATE TABLE public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,

    full_name TEXT NOT NULL DEFAULT '',
    email TEXT,

    height NUMERIC(5,2),
    current_weight NUMERIC(5,2),
    target_weight NUMERIC(5,2),

    age INTEGER,
    sex TEXT CHECK (sex IN ('MALE', 'FEMALE')),

    activity_level TEXT CHECK (
        activity_level IN (
            'SEDENTARY',
            'LIGHT',
            'MODERATE',
            'ACTIVE',
            'VERY_ACTIVE'
        )
    ),

    daily_calorie_target INTEGER,
    daily_budget INTEGER,

    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);


CREATE TABLE public.food_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL
        REFERENCES public.profiles(id) ON DELETE CASCADE,

    food_name TEXT NOT NULL,

    meal_type TEXT NOT NULL CHECK (
        meal_type IN (
            'BREAKFAST',
            'LUNCH',
            'DINNER',
            'SNACK'
        )
    ),

    calories INTEGER NOT NULL DEFAULT 0,
    carbs NUMERIC(8,2) DEFAULT 0,
    protein NUMERIC(8,2) DEFAULT 0,
    fat NUMERIC(8,2) DEFAULT 0,

    price INTEGER DEFAULT 0,

    image_url TEXT,
    notes TEXT DEFAULT '',

    is_homemade BOOLEAN DEFAULT FALSE,

    consumed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),

    CONSTRAINT valid_food_values CHECK (
        calories >= 0
        AND carbs >= 0
        AND protein >= 0
        AND fat >= 0
        AND price >= 0
    )
);


CREATE TABLE public.food_catalog (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    food_name TEXT NOT NULL,
    calories INTEGER NOT NULL DEFAULT 0,

    carbs NUMERIC(8,2) DEFAULT 0,
    protein NUMERIC(8,2) DEFAULT 0,
    fat NUMERIC(8,2) DEFAULT 0,

    default_price INTEGER DEFAULT 0,

    image_url TEXT,
    category TEXT,

    created_at TIMESTAMPTZ DEFAULT NOW()
);


CREATE TABLE public.weight_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL
        REFERENCES public.profiles(id) ON DELETE CASCADE,

    weight NUMERIC(5,2) NOT NULL,
    bmi NUMERIC(5,2),

    recorded_at TIMESTAMPTZ DEFAULT NOW(),

    CONSTRAINT valid_weight CHECK (weight > 0)
);


CREATE TABLE public.budget_predictions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL
        REFERENCES public.profiles(id) ON DELETE CASCADE,

    average_daily_cost INTEGER,
    predicted_monthly_cost INTEGER,
    budget_limit INTEGER,

    recommendation TEXT,

    created_at TIMESTAMPTZ DEFAULT NOW()
);
