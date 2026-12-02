
import 'package:flutter/material.dart';
import '../services/api_service.dart';
import 'property_details_screen.dart';

class TenantDashboard extends StatefulWidget {
  final Map<String, dynamic> user;

  const TenantDashboard({super.key, required this.user});

  @override
  State<TenantDashboard> createState() => _TenantDashboardState();
}

class _TenantDashboardState extends State<TenantDashboard> {
  List<dynamic> properties = [];
  List<dynamic> requests = [];
  bool isLoading = true;

  int get tenantId => widget.user['id'] as int;

  @override
  void initState() {
    super.initState();
    loadDashboard();
  }

  Future<void> loadDashboard() async {
    setState(() => isLoading = true);

    try {
      final propertyData = await ApiService.get('/properties');
      final requestData =
          await ApiService.get('/requests/tenant/$tenantId');

      if (!mounted) return;

      setState(() {
        properties = propertyData as List<dynamic>;
        requests = requestData as List<dynamic>;
      });
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(e.toString())),
      );
    } finally {
      if (mounted) setState(() => isLoading = false);
    }
  }

  Future<void> cancelRequest(int requestId) async {
    try {
      await ApiService.patch(
        '/requests/$requestId/cancel?tenantId=$tenantId',
      );

      if (!mounted) return;

      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Request cancelled successfully')),
      );

      await loadDashboard();
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(e.toString())),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final tenantName = widget.user['name'] ?? 'Tenant';

    return DefaultTabController(
      length: 2,
      child: Scaffold(
        appBar: AppBar(
          title: const Text(
            'RentEase',
            style: TextStyle(fontWeight: FontWeight.bold),
          ),
          actions: [
            IconButton(
              onPressed: loadDashboard,
              icon: const Icon(Icons.refresh),
            ),
          ],
          bottom: const TabBar(
            tabs: [
              Tab(icon: Icon(Icons.home_work), text: 'Properties'),
              Tab(icon: Icon(Icons.request_page), text: 'My Requests'),
            ],
          ),
        ),
        body: isLoading
            ? const Center(child: CircularProgressIndicator())
            : TabBarView(
                children: [
                  _buildPropertiesTab(tenantName),
                  _buildRequestsTab(),
                ],
              ),
      ),
    );
  }

  Widget _buildPropertiesTab(String tenantName) {
    return RefreshIndicator(
      onRefresh: loadDashboard,
      child: ListView(
        padding: const EdgeInsets.all(20),
        children: [
          Text(
            'Welcome, $tenantName!',
            style: const TextStyle(
              fontSize: 24,
              fontWeight: FontWeight.bold,
            ),
          ),
          const SizedBox(height: 6),
          const Text(
            'Find your perfect rental home.',
            style: TextStyle(color: Colors.grey),
          ),
          const SizedBox(height: 22),
          const Text(
            'Available Properties',
            style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold),
          ),
          const SizedBox(height: 12),
          if (properties.isEmpty)
            const Padding(
              padding: EdgeInsets.all(20),
              child: Center(child: Text('No properties available currently.')),
            ),
          ...properties.map((property) {
            return Card(
              margin: const EdgeInsets.only(bottom: 14),
              child: ListTile(
                contentPadding: const EdgeInsets.all(14),
                leading: const CircleAvatar(
                  radius: 26,
                  child: Icon(Icons.home, size: 28),
                ),
                title: Text(
                  property['title'] ?? '',
                  style: const TextStyle(fontWeight: FontWeight.bold),
                ),
                subtitle: Padding(
                  padding: const EdgeInsets.only(top: 8),
                  child: Text(
                    '${property['location']}\n'
                    '₹${property['rent']} / month\n'
                    '${property['bedrooms']} Bedrooms • '
                    '${property['bathrooms']} Bathrooms',
                  ),
                ),
                isThreeLine: true,
                trailing: const Icon(Icons.arrow_forward_ios, size: 16),
                onTap: () {
                  Navigator.push(
                    context,
                    MaterialPageRoute(
                      builder: (_) => PropertyDetailsScreen(
                        property: Map<String, dynamic>.from(property),
                        user: widget.user,
                      ),
                    ),
                  ).then((_) => loadDashboard());
                },
              ),
            );
          }),
        ],
      ),
    );
  }

  Widget _buildRequestsTab() {
    return RefreshIndicator(
      onRefresh: loadDashboard,
      child: ListView(
        padding: const EdgeInsets.all(20),
        children: [
          const Text(
            'My Rental Requests',
            style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold),
          ),
          const SizedBox(height: 15),
          if (requests.isEmpty)
            const Center(child: Text('You have not submitted any requests.')),
          ...requests.map((request) {
            final status = request['status'] ?? 'PENDING';

            return Card(
              margin: const EdgeInsets.only(bottom: 12),
              child: Padding(
                padding: const EdgeInsets.all(14),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      request['propertyTitle'] ?? 'Property',
                      style: const TextStyle(
                        fontWeight: FontWeight.bold,
                        fontSize: 17,
                      ),
                    ),
                    const SizedBox(height: 8),
                    Text('Request ID: ${request['id']}'),
                    Text('Status: $status'),
                    if (status == 'PENDING') ...[
                      const SizedBox(height: 10),
                      Align(
                        alignment: Alignment.centerRight,
                        child: TextButton(
                          onPressed: () => cancelRequest(
                            request['id'] as int,
                          ),
                          child: const Text(
                            'Cancel Request',
                            style: TextStyle(color: Colors.red),
                          ),
                        ),
                      ),
                    ],
                  ],
                ),
              ),
            );
          }),
        ],
      ),
    );
  }
}
