import 'package:material_ui/material_ui.dart';

import '../core/api_client.dart';

/// Écran de connexion : courriel + mot de passe.
/// L'inscription reste sur invitation et se fait via le web.
class ConnexionEcran extends StatefulWidget {
  const ConnexionEcran({super.key, required this.api, required this.aConnecte});

  final ApiClient api;
  final VoidCallback aConnecte;

  @override
  State<ConnexionEcran> createState() => _ConnexionEcranState();
}

class _ConnexionEcranState extends State<ConnexionEcran> {
  final _formulaire = GlobalKey<FormState>();
  final _email = TextEditingController();
  final _motDePasse = TextEditingController();
  bool _enCours = false;
  String? _erreur;

  @override
  void dispose() {
    _email.dispose();
    _motDePasse.dispose();
    super.dispose();
  }

  Future<void> _seConnecter() async {
    if (!_formulaire.currentState!.validate()) return;
    setState(() {
      _enCours = true;
      _erreur = null;
    });
    try {
      await widget.api.connecter(_email.text.trim(), _motDePasse.text);
      widget.aConnecte();
    } on ApiException catch (erreur) {
      setState(() => _erreur = erreur.message);
    } catch (_) {
      setState(() => _erreur = 'Connexion impossible. Vérifiez le réseau.');
    } finally {
      if (mounted) setState(() => _enCours = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Center(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(24),
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 420),
            child: Form(
              key: _formulaire,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  const Text('IPNETVIBES',
                      textAlign: TextAlign.center,
                      style: TextStyle(fontSize: 28, fontWeight: FontWeight.w700, letterSpacing: 2)),
                  const SizedBox(height: 32),
                  TextFormField(
                    controller: _email,
                    decoration: const InputDecoration(labelText: 'Adresse e-mail', border: OutlineInputBorder()),
                    keyboardType: TextInputType.emailAddress,
                    autofillHints: const [AutofillHints.email],
                    validator: (valeur) =>
                        valeur != null && valeur.contains('@') ? null : 'Adresse e-mail invalide',
                  ),
                  const SizedBox(height: 16),
                  TextFormField(
                    controller: _motDePasse,
                    decoration: const InputDecoration(labelText: 'Mot de passe', border: OutlineInputBorder()),
                    obscureText: true,
                    autofillHints: const [AutofillHints.password],
                    validator: (valeur) =>
                        valeur != null && valeur.length >= 8 ? null : '8 caractères minimum',
                    onFieldSubmitted: (_) => _seConnecter(),
                  ),
                  const SizedBox(height: 24),
                  if (_erreur != null)
                    Padding(
                      padding: const EdgeInsets.only(bottom: 16),
                      child: Text(_erreur!, style: const TextStyle(color: Color(0xFF9B1C1C))),
                    ),
                  FilledButton(
                    onPressed: _enCours ? null : _seConnecter,
                    child: _enCours
                        ? const SizedBox(height: 20, width: 20, child: CircularProgressIndicator(strokeWidth: 2))
                        : const Text('Se connecter'),
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}
