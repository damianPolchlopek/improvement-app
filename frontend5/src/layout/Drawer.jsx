import * as React from 'react';
import {
  Box,
  Drawer,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  ListSubheader,
  Typography,
} from '@mui/material';

import { Link, useLocation } from 'react-router-dom';

import Logo from './Logo';

import { useTranslation } from 'react-i18next';
import { MENU_ITEMS as menuItems, isPathActive } from './MenuItems';
import { HAIRLINE } from '../tokens';

// Szuflada (menu mobilne) w tych samych kolorach co toolbar: grafitowe tło, szary tekst,
// aktywna podstrona w kolorze przewodnim – bez niebieskich bloków kategorii.
const paperSx = {
  bgcolor: 'toolbar.background',
  backgroundImage: 'none',
  borderRight: HAIRLINE,
  scrollbarWidth: 'none',
  '&::-webkit-scrollbar': { display: 'none' },
};

const categorySx = {
  display: 'flex',
  alignItems: 'center',
  gap: 1,
  px: 2.5,
  pt: 2,
  pb: 0.75,
  lineHeight: 1.5,
  bgcolor: 'transparent',
  color: 'toolbar.text',
  fontSize: 11,
  fontWeight: 600,
  letterSpacing: 0.8,
  textTransform: 'uppercase',
  '& svg': { fontSize: 16 },
};

const itemSx = (active) => ({
  mx: 1,
  my: 0.25,
  py: 0.75,
  px: 1.5,
  borderRadius: 2,
  color: active ? 'primary.main' : 'text.secondary',
  bgcolor: active ? 'primaryTint.strong' : 'transparent',
  '& .MuiListItemIcon-root': { color: active ? 'primary.main' : 'toolbar.text' },
  '&:hover': {
    bgcolor: active ? 'primaryTint.strong' : 'toolbar.hover',
    color: active ? 'primary.main' : 'text.primary',
  },
});

export default function DrawerComponent({ slotProps, ...props }) {
  const { t } = useTranslation();
  const { pathname } = useLocation();

  return (
    <Drawer {...props} slotProps={{ ...slotProps, paper: { ...slotProps?.paper, sx: paperSx } }}>
      <Box
        sx={{
          display: 'flex',
          alignItems: 'center',
          gap: 1.25,
          px: 2.5,
          minHeight: 52,
          borderBottom: HAIRLINE,
        }}
      >
        <Logo size={30} />
        <Typography variant="subtitle1" sx={{ fontWeight: 600, letterSpacing: 0.3 }}>
          Grindtrack
        </Typography>
      </Box>

      <Box component="nav" sx={{ pb: 2 }}>
        {menuItems(t).map(({ category, subPages, icon, exact }) => (
          <List
            key={category}
            disablePadding
            subheader={
              <ListSubheader disableSticky sx={categorySx}>
                {icon}
                {category}
              </ListSubheader>
            }
          >
            {subPages.map(({ name, icon, path }) => {
              const active = isPathActive(pathname, path, exact);
              return (
                // Link routera (bez przeładowania strony); po wyborze menu się zamyka.
                <ListItemButton
                  key={name}
                  sx={itemSx(active)}
                  component={Link}
                  to={path}
                  aria-current={active ? 'page' : undefined}
                  onClick={() => props.onClose?.()}
                >
                  <ListItemIcon>{icon}</ListItemIcon>
                  <ListItemText>{name}</ListItemText>
                </ListItemButton>
              );
            })}
          </List>
        ))}
      </Box>
    </Drawer>
  );
}
