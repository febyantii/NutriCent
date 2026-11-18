
-- ============================================
-- NUTRICENT - DATABASE INDEXES
-- Migration: 003_indexes.sql
-- ============================================

-- Food logs: filter berdasarkan user dan tanggal konsumsi
CREATE INDEX idx_food_logs_user_consumed
ON public.food_logs(user_id, consumed_at);

-- Weight logs: filter berdasarkan user dan tanggal pencatatan
CREATE INDEX idx_weight_logs_user_recorded
ON public.weight_logs(user_id, recorded_at DESC);

-- Budget predictions: filter berdasarkan user dan tanggal pembuatan
CREATE INDEX idx_budget_predictions_user
ON public.budget_predictions(user_id, created_at DESC);
