package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStatus
import com.anlarsinsoftware.deliverytrackingapp.feature.route.databinding.ItemRouteBinding

class RouteAdapter(
    private val onItemClick: (DailyRoute) -> Unit
) : ListAdapter<DailyRoute, RouteAdapter.RouteViewHolder>(DiffCallback) {

    inner class RouteViewHolder(
        private val binding: ItemRouteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(route: DailyRoute) {
            binding.tvRouteName.text = route.routeName
            binding.tvRouteDate.text = route.routeDate
            binding.chipStatus.text = route.status.displayName
            binding.tvStopCount.text = "${route.stopCount} Durak"
            val delivered = route.stops.count { it.status == DeliveryStatus.DELIVERED }
            binding.tvDeliveredCount.text = "$delivered Teslim"
            binding.root.setOnClickListener { onItemClick(route) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RouteViewHolder {
        val binding = ItemRouteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RouteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RouteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private companion object DiffCallback : DiffUtil.ItemCallback<DailyRoute>() {
        override fun areItemsTheSame(oldItem: DailyRoute, newItem: DailyRoute) =
            oldItem.routeId == newItem.routeId

        override fun areContentsTheSame(oldItem: DailyRoute, newItem: DailyRoute) =
            oldItem == newItem
    }
}
