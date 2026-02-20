-- Replace is_meal_on (boolean) with meal_status (enum: ON, OFF, DOUBLE)
DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = current_schema() AND table_name = 'meal_preferences') THEN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = current_schema() AND table_name = 'meal_preferences' AND column_name = 'meal_status') THEN
      ALTER TABLE meal_preferences ADD COLUMN meal_status VARCHAR(20) DEFAULT 'OFF';
      IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = current_schema() AND table_name = 'meal_preferences' AND column_name = 'is_meal_on') THEN
        UPDATE meal_preferences SET meal_status = CASE WHEN is_meal_on = true THEN 'ON' ELSE 'OFF' END WHERE meal_status = 'OFF';
        ALTER TABLE meal_preferences DROP COLUMN is_meal_on;
      END IF;
      UPDATE meal_preferences SET meal_status = 'OFF' WHERE meal_status IS NULL;
      ALTER TABLE meal_preferences ALTER COLUMN meal_status SET NOT NULL;
      ALTER TABLE meal_preferences ALTER COLUMN meal_status SET DEFAULT 'OFF';
    END IF;
  END IF;
END $$;
