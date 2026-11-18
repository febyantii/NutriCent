# NutriCent Database Schema

## 1. profiles

Stores user profile information.

| Column | Type | Description |
|---|---|---|
| id | UUID | User ID |
| full_name | TEXT | Full name |
| height | DOUBLE | Height in cm |
| weight | DOUBLE | Current weight |
| target_weight | DOUBLE | Target weight |
| daily_calorie_target | INTEGER | Daily calorie target |
| monthly_budget | INTEGER | Monthly budget |
| updated_at | TIMESTAMPTZ | Last update |

## 2. food_logs

Stores food consumption records.

| Column | Type | Description |
|---|---|---|
| id | UUID | Food log ID |
| user_id | UUID | Owner ID |
| food_catalog_id | UUID | Catalog reference |
| food_name | TEXT | Food name |
| meal_type | TEXT | Meal category |
| calories | INTEGER | Calories |
| carbs | DOUBLE | Carbohydrates |
| protein | DOUBLE | Protein |
| fat | DOUBLE | Fat |
| price | INTEGER | Food price |
| image_url | TEXT | Food image |
| notes | TEXT | Notes |
| is_homemade | BOOLEAN | Homemade status |
| is_deleted | BOOLEAN | Deletion marker |
| consumed_at | TIMESTAMPTZ | Consumption time |
| updated_at | TIMESTAMPTZ | Last update |

## 3. food_catalog

Stores master food information.

## 4. weight_logs

Stores user weight history.

## 5. budget_predictions

Stores optional budget prediction results.

## 6. Security

All user-owned tables use Row Level Security.

The authenticated user's ID must match the record owner ID.