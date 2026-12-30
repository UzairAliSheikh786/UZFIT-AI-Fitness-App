package com.uzfit.app.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.uzfit.app.fragments.OverviewFragment;
import com.uzfit.app.fragments.ProgressFragment;
import com.uzfit.app.fragments.WorkoutsFragment;

/**
 * ViewPager2 adapter providing the 3 dashboard tab fragments.
 */
public class DashboardPagerAdapter extends FragmentStateAdapter {

    public DashboardPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 1) {
            return new WorkoutsFragment();
        } else if (position == 2) {
            return new ProgressFragment();
        }
        return new OverviewFragment();
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
