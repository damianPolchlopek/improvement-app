import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { DatePicker, LocalizationProvider } from '@mui/x-date-pickers';
import { AdapterDayjs } from '@mui/x-date-pickers/AdapterDayjs';
import dayjs from 'dayjs';
import { fieldSx } from '../../tokens';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import { queryClient } from '../../utils/REST';
import REST from '../../utils/REST';
import { MealSelectionProvider, useMealSelection } from '../../context/MealSelectionContext';
import { toDailyMealPayload } from '../../context/dailyMealPayload';
import { useSnackbar } from '../../component/snackbar/SnackbarProvider';
import DietDaySummaryForm from '../component/dietSummaryForm/DietDaySummaryForm';
import { Button, CircularProgress } from '@mui/material';
import { AddCircleOutlined, Save } from '@mui/icons-material';

const API_DATE_FORMAT = 'YYYY-MM-DD';
const DISPLAY_DATE_FORMAT = 'DD-MM-YYYY';

// Własny stan wyboru posiłków na każde wejście w widok: nic nie przechodzi
// z edycji innego dnia ani z poprzedniego (zapisanego) dodawania.
export default function AddDietDayView() {
  return (
    <MealSelectionProvider>
      <AddDietDayContent />
    </MealSelectionProvider>
  );
}

function AddDietDayContent() {
  const { t } = useTranslation();
  const { showSnackbar } = useSnackbar();
  const navigate = useNavigate();
  const { selectedMeals } = useMealSelection();
  // Domyślnie dzisiaj; można wybrać wcześniejszy dzień
  const [date, setDate] = useState(() => dayjs());

  const createDietSummaryMutation = useMutation({
    mutationFn: () => {
      return REST.createDietSummary({
        meals: selectedMeals.map(toDailyMealPayload),
        date: date.format(API_DATE_FORMAT),
      });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['diet-summaries'] });
      showSnackbar(t('food.dietDaySaved'), 'success');
      navigate('/app/food/statistics');
    },
    onError: () => {
      showSnackbar(t('food.failedAddDietSummary'), 'error');
    },
  });

  const handleSave = () => {
    if (selectedMeals.length === 0) {
      showSnackbar(t('food.noMealsSelected'), 'warning');
      return;
    }

    createDietSummaryMutation.mutate();
  };

  return (
    <DietDaySummaryForm
      icon={<AddCircleOutlined />}
      title={t('food.addDietDay')}
      description={t('food.addDietDayDesc')}
    >
      <LocalizationProvider dateAdapter={AdapterDayjs}>
        <DatePicker
          label={t('food.dietDayDate')}
          value={date}
          onChange={(newDate) => setDate(newDate)}
          format={DISPLAY_DATE_FORMAT}
          disableFuture
          slotProps={{ textField: { size: 'small', sx: { ...fieldSx, width: 170 } } }}
        />
      </LocalizationProvider>
      <Button
        variant="contained"
        onClick={handleSave}
        disabled={
          createDietSummaryMutation.isPending || selectedMeals.length === 0 || !date?.isValid()
        }
        startIcon={
          createDietSummaryMutation.isPending ? (
            <CircularProgress color="inherit" size={20} />
          ) : (
            <Save />
          )
        }
      >
        {t('food.saveDietDay')}
      </Button>
    </DietDaySummaryForm>
  );
}
