
-- ============================================
-- NUTRICENT - ROW LEVEL SECURITY
-- Migration: 002_rls_policies.sql
-- ============================================

-- Enable RLS
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.food_logs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.food_catalog ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.weight_logs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.budget_predictions ENABLE ROW LEVEL SECURITY;


-- PROFILES
CREATE POLICY "Users can view own profile"
ON public.profiles
FOR SELECT
TO authenticated
USING (auth.uid() = id);

CREATE POLICY "Users can insert own profile"
ON public.profiles
FOR INSERT
TO authenticated
WITH CHECK (auth.uid() = id);

CREATE POLICY "Users can update own profile"
ON public.profiles
FOR UPDATE
TO authenticated
USING (auth.uid() = id)
WITH CHECK (auth.uid() = id);


-- FOOD LOGS
CREATE POLICY "Users can view own food logs"
ON public.food_logs
FOR SELECT
TO authenticated
USING (auth.uid() = user_id);

CREATE POLICY "Users can insert own food logs"
ON public.food_logs
FOR INSERT
TO authenticated
WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can update own food logs"
ON public.food_logs
FOR UPDATE
TO authenticated
USING (auth.uid() = user_id)
WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can delete own food logs"
ON public.food_logs
FOR DELETE
TO authenticated
USING (auth.uid() = user_id);


-- FOOD CATALOG
CREATE POLICY "Authenticated users can view food catalog"
ON public.food_catalog
FOR SELECT
TO authenticated
USING (true);


-- WEIGHT LOGS
CREATE POLICY "Users can view own weight logs"
ON public.weight_logs
FOR SELECT
TO authenticated
USING (auth.uid() = user_id);

CREATE POLICY "Users can insert own weight logs"
ON public.weight_logs
FOR INSERT
TO authenticated
WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can update own weight logs"
ON public.weight_logs
FOR UPDATE
TO authenticated
USING (auth.uid() = user_id)
WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can delete own weight logs"
ON public.weight_logs
FOR DELETE
TO authenticated
USING (auth.uid() = user_id);


-- BUDGET PREDICTIONS
CREATE POLICY "Users can view own budget predictions"
ON public.budget_predictions
FOR SELECT
TO authenticated
USING (auth.uid() = user_id);

CREATE POLICY "Users can insert own budget predictions"
ON public.budget_predictions
FOR INSERT
TO authenticated
WITH CHECK (auth.uid() = user_id);
