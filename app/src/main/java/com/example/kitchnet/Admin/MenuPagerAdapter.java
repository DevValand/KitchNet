package com.example.kitchnet.Admin;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class MenuPagerAdapter extends FragmentStateAdapter {

    public MenuPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new CategoriesFragment();
            case 1:
                return new ItemsFragment();
            case 2:
                return new ModifiersFragment();
            case 3:
                return new AvailabilityFragment();
            default:
                return new CategoriesFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 4; // number of tabs
    }
}

