
import 'package:flutter/material.dart';
import '../services/api_service.dart';

class AddPropertyScreen extends StatefulWidget {
  final int ownerId;
  final Map<String, dynamic>? property;

  const AddPropertyScreen({
    super.key,
    required this.ownerId,
    this.property,
  });

  @override
  State<AddPropertyScreen> createState() => _AddPropertyScreenState();
}

class _AddPropertyScreenState extends State<AddPropertyScreen> {
  final _formKey = GlobalKey<FormState>();

  final titleController = TextEditingController();
  final descriptionController = TextEditingController();
  final locationController = TextEditingController();
  final rentController = TextEditingController();
  final bedroomsController = TextEditingController();
  final bathroomsController = TextEditingController();

  String propertyType = 'Apartment';
  bool isLoading = false;

  bool get isEditing => widget.property != null;

  @override
  void initState() {
    super.initState();

    if (isEditing) {
      final property = widget.property!;

      titleController.text = property['title']?.toString() ?? '';
      descriptionController.text =
          property['description']?.toString() ?? '';
      locationController.text = property['location']?.toString() ?? '';
      rentController.text = property['rent']?.toString() ?? '';
      bedroomsController.text = property['bedrooms']?.toString() ?? '';
      bathroomsController.text = property['bathrooms']?.toString() ?? '';

      propertyType = property['propertyType']?.toString() ?? 'Apartment';
    }
  }

  @override
  void dispose() {
    titleController.dispose();
    descriptionController.dispose();
    locationController.dispose();
    rentController.dispose();
    bedroomsController.dispose();
    bathroomsController.dispose();
    super.dispose();
  }

  String? validateRequired(String? value) {
    if (value == null || value.trim().isEmpty) {
      return 'This field is required';
    }
    return null;
  }

  String? validateNumber(String? value) {
    if (value == null || value.trim().isEmpty) {
      return 'This field is required';
    }

    final number = double.tryParse(value);

    if (number == null || number <= 0) {
      return 'Enter a valid positive number';
    }

    return null;
  }

  String? validateCount(String? value) {
    if (value == null || value.trim().isEmpty) {
      return 'This field is required';
    }

    final number = int.tryParse(value);

    if (number == null || number < 0) {
      return 'Enter a valid number';
    }

    return null;
  }

  Future<void> saveProperty() async {
    if (!_formKey.currentState!.validate()) {
      return;
    }

    setState(() {
      isLoading = true;
    });

    final Map<String, dynamic> data = {
      'title': titleController.text.trim(),
      'description': descriptionController.text.trim(),
      'location': locationController.text.trim(),
      'rent': double.parse(rentController.text.trim()),
      'bedrooms': int.parse(bedroomsController.text.trim()),
      'bathrooms': int.parse(bathroomsController.text.trim()),
      'propertyType': propertyType,
      'ownerId': widget.ownerId,
    };

    try {
      if (isEditing) {
        final propertyId = widget.property!['id'];

        await ApiService.put('/properties/$propertyId', data);
      } else {
        await ApiService.post('/properties', data);
      }

      if (!mounted) return;

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            isEditing
                ? 'Property updated successfully'
                : 'Property added successfully',
          ),
          backgroundColor: Colors.green,
        ),
      );

      Navigator.pop(context, true);
    } catch (e) {
      if (!mounted) return;

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(e.toString().replaceFirst('Exception: ', '')),
          backgroundColor: Colors.red,
        ),
      );
    } finally {
      if (mounted) {
        setState(() {
          isLoading = false;
        });
      }
    }
  }

  Widget buildTextField({
    required String label,
    required TextEditingController controller,
    required IconData icon,
    String? Function(String?)? validator,
    int maxLines = 1,
    TextInputType keyboardType = TextInputType.text,
  }) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 16),
      child: TextFormField(
        controller: controller,
        validator: validator ?? validateRequired,
        maxLines: maxLines,
        keyboardType: keyboardType,
        decoration: InputDecoration(
          labelText: label,
          prefixIcon: Icon(icon),
          border: OutlineInputBorder(
            borderRadius: BorderRadius.circular(12),
          ),
          filled: true,
          fillColor: Colors.white,
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(isEditing ? 'Edit Property' : 'Add Property'),
        backgroundColor: const Color(0xFF2563EB),
        foregroundColor: Colors.white,
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(20),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(
                isEditing
                    ? 'Update your property details'
                    : 'Enter your property details',
                style: const TextStyle(
                  fontSize: 20,
                  fontWeight: FontWeight.bold,
                ),
              ),

              const SizedBox(height: 20),

              buildTextField(
                label: 'Property Title',
                controller: titleController,
                icon: Icons.home,
              ),

              buildTextField(
                label: 'Description',
                controller: descriptionController,
                icon: Icons.description,
                maxLines: 3,
              ),

              buildTextField(
                label: 'Location',
                controller: locationController,
                icon: Icons.location_on,
              ),

              buildTextField(
                label: 'Monthly Rent',
                controller: rentController,
                icon: Icons.currency_rupee,
                keyboardType: TextInputType.number,
                validator: validateNumber,
              ),

              buildTextField(
                label: 'Bedrooms',
                controller: bedroomsController,
                icon: Icons.bed,
                keyboardType: TextInputType.number,
                validator: validateCount,
              ),

              buildTextField(
                label: 'Bathrooms',
                controller: bathroomsController,
                icon: Icons.bathtub,
                keyboardType: TextInputType.number,
                validator: validateCount,
              ),

              const SizedBox(height: 4),

              DropdownButtonFormField<String>(
                initialValue: propertyType,
                decoration: InputDecoration(
                  labelText: 'Property Type',
                  prefixIcon: const Icon(Icons.apartment),
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                  filled: true,
                  fillColor: Colors.white,
                ),
                items: const [
                  DropdownMenuItem(
                    value: 'Apartment',
                    child: Text('Apartment'),
                  ),
                  DropdownMenuItem(
                    value: 'House',
                    child: Text('House'),
                  ),
                  DropdownMenuItem(
                    value: 'Villa',
                    child: Text('Villa'),
                  ),
                  DropdownMenuItem(
                    value: 'PG',
                    child: Text('PG'),
                  ),
                  DropdownMenuItem(
                    value: 'Commercial',
                    child: Text('Commercial'),
                  ),
                ],
                onChanged: (value) {
                  if (value != null) {
                    setState(() {
                      propertyType = value;
                    });
                  }
                },
              ),

              const SizedBox(height: 28),

              SizedBox(
                height: 52,
                child: ElevatedButton(
                  onPressed: isLoading ? null : saveProperty,
                  style: ElevatedButton.styleFrom(
                    backgroundColor: const Color(0xFF2563EB),
                    foregroundColor: Colors.white,
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(12),
                    ),
                  ),
                  child: isLoading
                      ? const CircularProgressIndicator(
                          color: Colors.white,
                        )
                      : Text(
                          isEditing ? 'Update Property' : 'Add Property',
                          style: const TextStyle(
                            fontSize: 16,
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
